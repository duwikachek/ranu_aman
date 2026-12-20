-- CamBekas Supabase Schema
-- Jalankan script ini di Supabase Dashboard -> SQL Editor -> New Query

create table if not exists public.cameras (
  id text primary key,
  name text not null,
  device_model text not null default 'Android HP Bekas',
  pairing_code text not null,
  lens text not null default 'belakang',
  status text not null default 'live',
  quality text not null default '480p',
  battery integer not null default 100,
  is_charging boolean not null default true,
  temperature integer not null default 32,
  network_label text not null default 'Wi-Fi',
  network_type text not null default 'wifi',
  last_event_text text not null default 'Siap memantau',
  drive_auto boolean not null default true,
  low_light_enabled boolean not null default false,
  flashlight_enabled boolean not null default false,
  audio_enabled boolean not null default true,
  zoom numeric not null default 1,
  preview_image text not null default '',
  updated_at timestamptz not null default now()
);

create table if not exists public.events (
  id text primary key,
  camera_id text not null references public.cameras(id) on delete cascade,
  camera_name text not null,
  title text not null,
  subtitle text not null,
  type text not null default 'video',
  trigger text not null default 'motion',
  timestamp text not null,
  date_label text not null,
  resolution text not null default '720p',
  duration_sec integer not null default 0,
  duration_label text not null default '00:00',
  sync_status text not null default 'LOKAL',
  thumbnail text not null default '',
  created_at timestamptz not null default now()
);

-- Berikan hak akses tabel hanya ke role authenticated (pengguna yang sudah login)
revoke all on table public.cameras from anon;
revoke all on table public.events from anon;
grant usage on schema public to authenticated;
grant all privileges on table public.cameras to authenticated;
grant all privileges on table public.events to authenticated;

-- Aktifkan Row Level Security (RLS)
alter table public.cameras enable row level security;
alter table public.events enable row level security;

-- Kebijakan akses bersama keluarga (hanya pengguna yang sudah login)
drop policy if exists "Allow anon read write cameras" on public.cameras;
drop policy if exists "Allow authenticated read write cameras" on public.cameras;
create policy "Allow authenticated read write cameras"
  on public.cameras for all
  to authenticated
  using (true)
  with check (true);

drop policy if exists "Allow anon read write events" on public.events;
drop policy if exists "Allow authenticated read write events" on public.events;
create policy "Allow authenticated read write events"
  on public.events for all
  to authenticated
  using (true)
  with check (true);

-- Aktifkan Realtime untuk tabel cameras dan events (aman dijalankan ulang)
do $$
begin
  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'cameras'
  ) then
    alter publication supabase_realtime add table public.cameras;
  end if;

  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'events'
  ) then
    alter publication supabase_realtime add table public.events;
  end if;
end $$;
