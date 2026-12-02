-- VIHAN+ employee password-change approval workflow
create table if not exists public.password_change_requests (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  status text not null default 'Pending' check (status in ('Pending','Approved','Rejected','Completed')),
  admin_note text,
  created_at timestamptz not null default now(),
  decided_at timestamptz,
  completed_at timestamptz
);
create index if not exists password_change_requests_user_created_idx
  on public.password_change_requests(user_id, created_at desc);
alter table public.password_change_requests enable row level security;
drop policy if exists "Users can read own password requests; admins can read all" on public.password_change_requests;
create policy "Users can read own password requests; admins can read all"
on public.password_change_requests for select to authenticated
using (
  user_id = auth.uid()
  or exists (select 1 from public.profiles p where p.id = auth.uid() and p.role = 'admin' and p.is_active = true)
);
drop policy if exists "Users can submit own pending password request" on public.password_change_requests;
create policy "Users can submit own pending password request"
on public.password_change_requests for insert to authenticated
with check (user_id = auth.uid() and status = 'Pending' and admin_note is null);
grant select, insert on public.password_change_requests to authenticated;
