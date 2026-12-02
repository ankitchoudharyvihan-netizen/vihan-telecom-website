import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  const json = (body: unknown, status = 200) =>
    new Response(JSON.stringify(body), { status, headers: { ...corsHeaders, "Content-Type": "application/json" } });
  if (req.method !== "POST") return json({ success: false, error: "Method not allowed" }, 405);

  const url = Deno.env.get("SUPABASE_URL")!;
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY")!;
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
  const authHeader = req.headers.get("Authorization");
  if (!authHeader) return json({ success: false, error: "Sign-in required" }, 401);

  const callerClient = createClient(url, anonKey, { global: { headers: { Authorization: authHeader } } });
  const { data: authData, error: authError } = await callerClient.auth.getUser();
  if (authError || !authData.user) return json({ success: false, error: "Invalid session" }, 401);
  const user = authData.user;
  const adminClient = createClient(url, serviceKey, { auth: { persistSession: false } });

  let body: any;
  try { body = await req.json(); } catch { return json({ success: false, error: "Invalid JSON" }, 400); }

  if (body.action === "decide") {
    const { data: profile, error: profileError } = await adminClient
      .from("profiles").select("role,is_active").eq("id", user.id).single();
    if (profileError || profile?.role !== "admin" || profile?.is_active !== true)
      return json({ success: false, error: "Admin access required" }, 403);
    if (!body.requestId || !["approve", "reject"].includes(body.decision))
      return json({ success: false, error: "Invalid request" }, 400);
    const status = body.decision === "approve" ? "Approved" : "Rejected";
    const { data: request, error: requestError } = await adminClient
      .from("password_change_requests").update({
        status,
        admin_note: String(body.note || "").slice(0, 500) || null,
        decided_at: new Date().toISOString(),
      }).eq("id", body.requestId).eq("status", "Pending")
      .select("id").maybeSingle();
    if (requestError) return json({ success: false, error: requestError.message }, 500);
    if (!request) return json({ success: false, error: "Request is no longer pending" }, 409);
    return json({ success: true, status });
  }

  if (body.action === "complete") {
    const password = String(body.password || "");
    if (password.length < 8) return json({ success: false, error: "Password must be at least 8 characters" }, 400);
    const { data: request, error: requestError } = await adminClient
      .from("password_change_requests").select("id")
      .eq("user_id", user.id).eq("status", "Approved")
      .order("decided_at", { ascending: false }).limit(1).maybeSingle();
    if (requestError || !request) return json({ success: false, error: "No approved password request found" }, 403);
    const { error: updateError } = await adminClient.auth.admin.updateUserById(user.id, { password });
    if (updateError) return json({ success: false, error: updateError.message }, 400);
    const { error: finishError } = await adminClient.from("password_change_requests")
      .update({ status: "Completed", completed_at: new Date().toISOString() })
      .eq("id", request.id).eq("status", "Approved");
    if (finishError) return json({ success: false, error: "Password changed, but request status could not be finalized" }, 500);
    return json({ success: true });
  }

  return json({ success: false, error: "Unknown action" }, 400);
});
