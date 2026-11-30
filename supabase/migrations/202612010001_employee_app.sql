-- Vihan Employee App: employee-owned attendance, daily reports and private photo storage
-- Run once in Supabase SQL Editor after the initial Vihan schema.

alter table public.attendance add column if not exists user_id uuid references auth.users(id) on delete cascade;
create index if not exists idx_attendance_user_checkin on public.attendance(user_id,check_in desc);

drop policy if exists attendance_employee_select_own on public.attendance;
create policy attendance_employee_select_own on public.attendance for select to authenticated
using (user_id=auth.uid() or public.current_profile_role()='admin');
drop policy if exists attendance_employee_insert_own on public.attendance;
create policy attendance_employee_insert_own on public.attendance for insert to authenticated
with check (user_id=auth.uid() and public.current_profile_role()='employee');
drop policy if exists attendance_employee_update_own on public.attendance;
create policy attendance_employee_update_own on public.attendance for update to authenticated
using (user_id=auth.uid() or public.current_profile_role()='admin')
with check (user_id=auth.uid() or public.current_profile_role()='admin');

create table if not exists public.employee_daily_reports (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null references auth.users(id) on delete cascade,
 site_id uuid references public.sites(id) on delete set null,
 work_date date not null default current_date,
 description text not null,
 photo_path text,
 created_at timestamptz not null default now()
);
alter table public.employee_daily_reports enable row level security;
drop policy if exists employee_reports_select_own_or_admin on public.employee_daily_reports;
create policy employee_reports_select_own_or_admin on public.employee_daily_reports for select to authenticated
using (user_id=auth.uid() or public.current_profile_role()='admin');
drop policy if exists employee_reports_insert_own on public.employee_daily_reports;
create policy employee_reports_insert_own on public.employee_daily_reports for insert to authenticated
with check (user_id=auth.uid() and public.current_profile_role()='employee');
drop policy if exists employee_reports_update_own_or_admin on public.employee_daily_reports;
create policy employee_reports_update_own_or_admin on public.employee_daily_reports for update to authenticated
using (user_id=auth.uid() or public.current_profile_role()='admin')
with check (user_id=auth.uid() or public.current_profile_role()='admin');
drop policy if exists employee_reports_delete_admin on public.employee_daily_reports;
create policy employee_reports_delete_admin on public.employee_daily_reports for delete to authenticated
using (public.current_profile_role()='admin');

insert into storage.buckets(id,name,public,file_size_limit,allowed_mime_types)
values ('employee-work-photos','employee-work-photos',false,8388608,array['image/jpeg','image/png','image/webp'])
on conflict (id) do update set public=false,file_size_limit=8388608,allowed_mime_types=array['image/jpeg','image/png','image/webp'];

drop policy if exists employee_work_photos_read_own_or_admin on storage.objects;
create policy employee_work_photos_read_own_or_admin on storage.objects for select to authenticated
using (bucket_id='employee-work-photos' and ((storage.foldername(name))[1]=auth.uid()::text or public.current_profile_role()='admin'));
drop policy if exists employee_work_photos_insert_own on storage.objects;
create policy employee_work_photos_insert_own on storage.objects for insert to authenticated
with check (bucket_id='employee-work-photos' and (storage.foldername(name))[1]=auth.uid()::text and public.current_profile_role()='employee');
drop policy if exists employee_work_photos_delete_own_or_admin on storage.objects;
create policy employee_work_photos_delete_own_or_admin on storage.objects for delete to authenticated
using (bucket_id='employee-work-photos' and ((storage.foldername(name))[1]=auth.uid()::text or public.current_profile_role()='admin'));
