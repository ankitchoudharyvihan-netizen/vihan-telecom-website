-- VIHAN+ separate Employee ID (login username remains separate)
alter table public.employees
add column if not exists employee_id text;

create unique index if not exists employees_employee_id_unique
on public.employees (upper(employee_id))
where employee_id is not null;
