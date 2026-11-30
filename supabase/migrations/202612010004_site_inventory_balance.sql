-- Site-wise inventory allocation and consumption ledger.
-- An approved site_material_requests row is the site's allocated stock.
create table if not exists public.site_material_usage (
 id uuid primary key default gen_random_uuid(),
 request_id uuid not null references public.site_material_requests(id) on delete restrict,
 user_id uuid not null references auth.users(id) on delete cascade,
 used_quantity numeric(12,2) not null check (used_quantity > 0),
 usage_date date not null default current_date,
 note text,
 created_at timestamptz not null default now()
);
alter table public.site_material_usage enable row level security;
-- Employees can view approved allocations so they can record usage against them.
drop policy if exists site_material_requests_select_own_or_approvers on public.site_material_requests;
create policy site_material_requests_select_own_or_approvers on public.site_material_requests for select to authenticated
 using (user_id=auth.uid() or public.current_profile_role() in ('admin','manager','cto') or (public.current_profile_role()='employee' and status='Approved'));
drop policy if exists site_material_usage_select_own_or_approvers on public.site_material_usage;
create policy site_material_usage_select_own_or_approvers
 on public.site_material_usage for select to authenticated
 using (
   user_id=auth.uid()
   or public.current_profile_role() in ('admin','manager','cto','employee')
 );
drop policy if exists site_material_usage_insert_employee on public.site_material_usage;
create policy site_material_usage_insert_employee
 on public.site_material_usage for insert to authenticated
 with check (user_id=auth.uid() and public.current_profile_role()='employee');
create or replace function public.validate_site_material_usage()
returns trigger language plpgsql security definer set search_path=public
as $$
declare req public.site_material_requests%rowtype;
declare already_used numeric(12,2);
begin
 select * into req from public.site_material_requests where id=new.request_id;
 if not found or req.status <> 'Approved' then
   raise exception 'Only approved material allocations can be used';
 end if;
 if new.user_id <> auth.uid() or public.current_profile_role() <> 'employee' then
   raise exception 'Only the signed-in employee can record site usage';
 end if;
 select coalesce(sum(used_quantity),0) into already_used
 from public.site_material_usage where request_id=new.request_id;
 if already_used + new.used_quantity > req.quantity then
   raise exception 'Usage exceeds available balance. Available: %', req.quantity-already_used;
 end if;
 return new;
end;
$$;
drop trigger if exists trg_validate_site_material_usage on public.site_material_usage;
create trigger trg_validate_site_material_usage
 before insert on public.site_material_usage
 for each row execute function public.validate_site_material_usage();
create index if not exists idx_site_material_usage_request on public.site_material_usage(request_id,usage_date desc);
