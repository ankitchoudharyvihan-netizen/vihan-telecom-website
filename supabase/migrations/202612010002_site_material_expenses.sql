-- Vihan employee app: site material requests and site expenses
create table if not exists public.site_material_requests (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null references auth.users(id) on delete cascade,
 site_id uuid not null references public.sites(id) on delete restrict,
 material_name text not null,
 quantity numeric(12,2) not null check (quantity > 0),
 unit text not null default 'Nos',
 details text,
 status text not null default 'Pending' check (status in ('Pending','Approved','Rejected','Issued')),
 created_at timestamptz not null default now()
);
alter table public.site_material_requests enable row level security;
drop policy if exists site_material_requests_select_own_or_admin on public.site_material_requests;
create policy site_material_requests_select_own_or_admin on public.site_material_requests for select to authenticated
using (user_id=auth.uid() or public.current_profile_role()='admin');
drop policy if exists site_material_requests_insert_employee on public.site_material_requests;
create policy site_material_requests_insert_employee on public.site_material_requests for insert to authenticated
with check (user_id=auth.uid() and public.current_profile_role()='employee');
drop policy if exists site_material_requests_update_admin on public.site_material_requests;
create policy site_material_requests_update_admin on public.site_material_requests for update to authenticated
using (public.current_profile_role()='admin') with check (public.current_profile_role()='admin');
drop policy if exists site_material_requests_delete_admin on public.site_material_requests;
create policy site_material_requests_delete_admin on public.site_material_requests for delete to authenticated
using (public.current_profile_role()='admin');

create table if not exists public.site_expenses (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null references auth.users(id) on delete cascade,
 site_id uuid not null references public.sites(id) on delete restrict,
 expense_date date not null default current_date,
 category text not null,
 amount numeric(14,2) not null check (amount > 0),
 description text not null,
 status text not null default 'Pending' check (status in ('Pending','Approved','Rejected','Paid')),
 created_at timestamptz not null default now()
);
alter table public.site_expenses enable row level security;
drop policy if exists site_expenses_select_own_or_admin on public.site_expenses;
create policy site_expenses_select_own_or_admin on public.site_expenses for select to authenticated
using (user_id=auth.uid() or public.current_profile_role()='admin');
drop policy if exists site_expenses_insert_employee on public.site_expenses;
create policy site_expenses_insert_employee on public.site_expenses for insert to authenticated
with check (user_id=auth.uid() and public.current_profile_role()='employee');
drop policy if exists site_expenses_update_admin on public.site_expenses;
create policy site_expenses_update_admin on public.site_expenses for update to authenticated
using (public.current_profile_role()='admin') with check (public.current_profile_role()='admin');
drop policy if exists site_expenses_delete_admin on public.site_expenses;
create policy site_expenses_delete_admin on public.site_expenses for delete to authenticated
using (public.current_profile_role()='admin');

create index if not exists idx_site_material_requests_site_created on public.site_material_requests(site_id,created_at desc);
create index if not exists idx_site_expenses_site_date on public.site_expenses(site_id,expense_date desc);
