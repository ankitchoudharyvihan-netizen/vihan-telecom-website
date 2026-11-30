-- Material approval: Admin, Manager or CTO can review employee requests.
-- Run after 202612010002_site_material_expenses.sql.

-- Add CTO as a supported profile role (Manager already exists in the base schema).
alter table public.profiles drop constraint if exists profiles_role_check;
alter table public.profiles add constraint profiles_role_check
 check (role in ('admin','partner','manager','cto','employee','warehouse','authorization'));

alter table public.site_material_requests
 add column if not exists approved_by uuid references auth.users(id) on delete set null,
 add column if not exists approved_at timestamptz,
 add column if not exists approval_note text;

-- Employees see their own requests; the three approver roles can see all requests.
drop policy if exists site_material_requests_select_own_or_admin on public.site_material_requests;
drop policy if exists site_material_requests_select_own_or_approvers on public.site_material_requests;
create policy site_material_requests_select_own_or_approvers
 on public.site_material_requests for select to authenticated
 using (
   user_id=auth.uid()
   or public.current_profile_role() in ('admin','manager','cto')
 );

-- Only Admin, Manager or CTO can change a request's approval fields.
drop policy if exists site_material_requests_update_admin on public.site_material_requests;
drop policy if exists site_material_requests_update_approvers on public.site_material_requests;
create policy site_material_requests_update_approvers
 on public.site_material_requests for update to authenticated
 using (public.current_profile_role() in ('admin','manager','cto'))
 with check (
   public.current_profile_role() in ('admin','manager','cto')
   and approved_by=auth.uid()
   and status in ('Approved','Rejected','Issued','Pending')
 );

-- Protect the employee-submitted request details from being altered during approval.
create or replace function public.protect_site_material_request_details()
returns trigger language plpgsql security invoker set search_path=public
as $$
begin
 if old.user_id is distinct from new.user_id
    or old.site_id is distinct from new.site_id
    or old.material_name is distinct from new.material_name
    or old.quantity is distinct from new.quantity
    or old.unit is distinct from new.unit
    or old.details is distinct from new.details
    or old.created_at is distinct from new.created_at then
   raise exception 'Submitted material request details cannot be changed';
 end if;
 if new.status is distinct from old.status or new.approved_by is distinct from old.approved_by then
   if public.current_profile_role() not in ('admin','manager','cto') then
     raise exception 'Only Admin, Manager or CTO can approve material requests';
   end if;
   new.approved_at=now();
   new.approved_by=auth.uid();
 end if;
 return new;
end;
$$;

drop trigger if exists trg_protect_site_material_request_details on public.site_material_requests;
create trigger trg_protect_site_material_request_details
 before update on public.site_material_requests
 for each row execute function public.protect_site_material_request_details();

create index if not exists idx_site_material_requests_status_created
 on public.site_material_requests(status,created_at desc);
