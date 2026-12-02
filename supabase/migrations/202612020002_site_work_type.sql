alter table public.sites
add column if not exists work_type text;

comment on column public.sites.work_type is
'Assigned site work category such as Mount Installation, DG Work, IBS, AMC, Civil, EB or other work';
