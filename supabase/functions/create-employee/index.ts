import { createClient } from "npm:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

const reply = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });

const normalizeUsername = (value: string) =>
  value.toLowerCase().trim().replace(/[^a-z0-9._-]/g, "");

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return reply({ error: "Method not allowed" }, 405);

  const url = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!url || !anonKey || !serviceKey) return reply({ error: "Server configuration is incomplete." }, 500);

  const authHeader = req.headers.get("Authorization") || "";
  if (!authHeader.startsWith("Bearer ")) return reply({ error: "Please sign in as admin." }, 401);

  const caller = createClient(url, anonKey, {
    global: { headers: { Authorization: authHeader } },
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const { data: authData, error: authError } = await caller.auth.getUser();
  if (authError || !authData.user) return reply({ error: "Invalid login session." }, 401);

  const admin = createClient(url, serviceKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const { data: adminProfile, error: profileError } = await admin
    .from("profiles").select("role,is_active").eq("id", authData.user.id).single();
  if (profileError || adminProfile?.role !== "admin" || !adminProfile.is_active) {
    return reply({ error: "Only an active admin can create employee accounts." }, 403);
  }

  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return reply({ error: "Invalid request body." }, 400); }

  const name = String(body.name || "").trim();
  const username = normalizeUsername(String(body.username || ""));
  const employeeId = String(body.employeeId || "").trim().toUpperCase();
  const employeeCode = String(body.employeeCode || username).trim();
  const mobile = String(body.mobile || "").trim();
  const designation = String(body.designation || "").trim();
  const password = String(body.password || "");
  

  if (!name || !employeeId || !username || !password) {
    return reply({ error: "Name, Employee ID, username and temporary password are required." }, 400);
  }
  if (!/^[A-Z0-9_-]{2,24}$/.test(employeeId)) return reply({ error: "Employee ID must be 2–24 letters/numbers or - _ characters." }, 400);
  if (!/^[a-z0-9._-]{3,32}$/.test(username)) {
    return reply({ error: "Username must be 3–32 letters/numbers or . _ - characters." }, 400);
  }
  if (password.length < 8) return reply({ error: "Temporary password must be at least 8 characters." }, 400);

  const { data: existingId } = await admin.from("employees").select("id").eq("employee_id", employeeId).maybeSingle();
  if (existingId) return reply({ error: "This Employee ID is already registered." }, 409);

  const email = username + "@login.vihansoft.in";
  const { data: existingEmployee } = await admin.from("employees")
    .select("id").eq("employee_code", employeeCode).maybeSingle();
  if (existingEmployee) return reply({ error: "This username is already registered." }, 409);

  const { data: created, error: createError } = await admin.auth.admin.createUser({
    email,
    password,
    email_confirm: true,
    user_metadata: { full_name: name, employee_code: employeeCode, account_type: "employee" },
  });
  if (createError || !created.user) return reply({ error: createError?.message || "Could not create login account." }, 400);

  const userId = created.user.id;
  const { error: newProfileError } = await admin.from("profiles").insert({
    id: userId, full_name: name, phone: mobile || null, role: "employee", is_active: true,
    module_permissions: {},
  });
  if (newProfileError) {
    await admin.auth.admin.deleteUser(userId);
    return reply({ error: "Profile creation failed: " + newProfileError.message }, 500);
  }

  const { data: employee, error: employeeError } = await admin.from("employees").insert({
    employee_code: employeeCode, employee_id: employeeId, name, phone: mobile || null, designation: designation || null, status: "Active",
  }).select("id,employee_id,employee_code,name,phone,designation").single();

  if (employeeError) {
    await admin.from("profiles").delete().eq("id", userId);
    await admin.auth.admin.deleteUser(userId);
    return reply({ error: "Employee record creation failed: " + employeeError.message }, 500);
  }

  return reply({
    success: true,
    username,
    employee: { ...employee, auth_user_id: userId },
    message: "Employee login created successfully.",
  });
});