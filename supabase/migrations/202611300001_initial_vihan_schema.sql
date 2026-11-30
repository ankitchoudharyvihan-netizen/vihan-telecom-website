-- Vihan Telecom Services: production backend foundation
-- Apply in the Supabase SQL Editor after creating the Supabase project.
create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default '',
  phone text unique,
  role text not null default 'employee' check (role in ('admin','partner','manager','employee','warehouse','authorization')),
  is_active boolean not null default true,
  module_permissions jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create or replace function public.current_profile_role()
returns text language sql stable security definer set search_path=public
as $$ select role from public.profiles where id=auth.uid() and is_active=true $$;

create or replace function public.has_permission(p_module text, p_action text)
returns boolean language sql stable security definer set search_path=public
as $$
 select coalesce((
   select case
     when role='admin' then true
     when coalesce((module_permissions->p_module->>'full_access')::boolean,false) then true
     else coalesce((module_permissions->p_module->>p_action)::boolean,false)
   end
   from public.profiles where id=auth.uid() and is_active=true
 ),false)
$$;

create table if not exists public.sites (
 id uuid primary key default gen_random_uuid(),
 client text not null, name text not null, code text not null unique,
 latitude numeric, longitude numeric, address text,
 allocation_date date, completion_date date,
 status text not null default 'Pending' check(status in ('Pending','In Progress','Completed')),
 created_by uuid references auth.users(id), created_at timestamptz not null default now(), updated_at timestamptz not null default now()
);
create table if not exists public.employees (
 id uuid primary key default gen_random_uuid(),
 employee_code text unique, name text not null, phone text, designation text,
 joining_date date, salary numeric(12,2), status text not null default 'Active',
 created_at timestamptz not null default now()
);
create table if not exists public.purchase_orders (
 id uuid primary key default gen_random_uuid(), site_id uuid references public.sites(id),
 po_number text not null, client text, amount numeric(14,2) not null default 0,
 po_date date, status text not null default 'Pending', notes text,
 created_at timestamptz not null default now()
);
create table if not exists public.invoices (
 id uuid primary key default gen_random_uuid(), po_id uuid references public.purchase_orders(id),
 invoice_number text not null, amount numeric(14,2) not null default 0,
 invoice_date date, due_date date, status text not null default 'Pending',
 created_at timestamptz not null default now()
);
create table if not exists public.attendance (
 id uuid primary key default gen_random_uuid(), employee_id uuid references public.employees(id),
 site_id uuid references public.sites(id), check_in timestamptz, check_out timestamptz,
 latitude numeric, longitude numeric, notes text, created_at timestamptz not null default now()
);
create table if not exists public.vehicle_logs (
 id uuid primary key default gen_random_uuid(), employee_id uuid references public.employees(id),
 vehicle_number text, log_date date not null default current_date,
 start_km numeric, end_km numeric, distance_km numeric, notes text,
 created_at timestamptz not null default now()
);
create table if not exists public.materials (
 id uuid primary key default gen_random_uuid(), name text not null unique,
 unit text not null default 'Nos', minimum_stock numeric not null default 0,
 created_at timestamptz not null default now()
);
create table if not exists public.material_movements (
 id uuid primary key default gen_random_uuid(), material_id uuid not null references public.materials(id),
 movement text not null check(movement in ('Inward','Issue to Site','Return from Site','Outward')),
 site_id uuid references public.sites(id), quantity numeric not null check(quantity>0),
 unit_cost numeric(14,2) not null default 0, employee_id uuid references public.employees(id),
 reference text, movement_date date not null default current_date, created_by uuid references auth.users(id),
 created_at timestamptz not null default now()
);
create table if not exists public.expenses (
 id uuid primary key default gen_random_uuid(), site_id uuid references public.sites(id),
 category text, description text, amount numeric(14,2) not null default 0,
 expense_date date not null default current_date, status text not null default 'Pending',
 created_by uuid references auth.users(id), verified_by uuid references auth.users(id),
 created_at timestamptz not null default now()
);
create table if not exists public.audit_logs (
 id bigint generated always as identity primary key, actor_id uuid references auth.users(id),
 action text not null, table_name text not null, record_id text, details jsonb not null default '{}'::jsonb,
 created_at timestamptz not null default now()
);

alter table public.profiles enable row level security;
alter table public.sites enable row level security;
alter table public.employees enable row level security;
alter table public.purchase_orders enable row level security;
alter table public.invoices enable row level security;
alter table public.attendance enable row level security;
alter table public.vehicle_logs enable row level security;
alter table public.materials enable row level security;
alter table public.material_movements enable row level security;
alter table public.expenses enable row level security;
alter table public.audit_logs enable row level security;

-- Users can read their own profile. Only an admin can manage other users/permissions.
drop policy if exists profile_read_self_or_admin on public.profiles;
create policy profile_read_self_or_admin on public.profiles for select to authenticated
using (id=auth.uid() or public.current_profile_role()='admin');
drop policy if exists profile_admin_manage on public.profiles;
create policy profile_admin_manage on public.profiles for all to authenticated
using (public.current_profile_role()='admin') with check (public.current_profile_role()='admin');

-- Module-level permission enforcement is performed by PostgreSQL, not just hidden UI buttons.
do $$
declare t text; m text;
begin
 foreach t in array array['sites','employees','purchase_orders','invoices','attendance','vehicle_logs','materials','material_movements','expenses','audit_logs'] loop
   m := case t when 'purchase_orders' then 'orders' when 'material_movements' then 'warehouse' when 'materials' then 'warehouse' when 'attendance' then 'gps' when 'vehicle_logs' then 'vehicles' else t end;
   execute format('drop policy if exists %I on public.%I',t||'_view',t);
   execute format('create policy %I on public.%I for select to authenticated using (public.has_permission(%L,''view''))',t||'_view',t,m);
   execute format('drop policy if exists %I on public.%I',t||'_insert',t);
   execute format('create policy %I on public.%I for insert to authenticated with check (public.has_permission(%L,''add''))',t||'_insert',t,m);
   execute format('drop policy if exists %I on public.%I',t||'_update',t);
   execute format('create policy %I on public.%I for update to authenticated using (public.has_permission(%L,''edit'')) with check (public.has_permission(%L,''edit''))',t||'_update',t,m,m);
   execute format('drop policy if exists %I on public.%I',t||'_delete',t);
   execute format('create policy %I on public.%I for delete to authenticated using (public.has_permission(%L,''delete''))',t||'_delete',t,m);
 end loop;
end $$;

create index if not exists idx_sites_status on public.sites(status);
create index if not exists idx_material_movements_material_date on public.material_movements(material_id,movement_date);
create index if not exists idx_expenses_site_date on public.expenses(site_id,expense_date);
create index if not exists idx_attendance_employee_checkin on public.attendance(employee_id,check_in);
