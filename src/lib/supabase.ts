import { createClient } from '@supabase/supabase-js';
import { CameraDevice, EventClip } from '../types';

const supabaseUrl = import.meta.env.VITE_SUPABASE_URL as string | undefined;
const supabaseAnonKey = import.meta.env.VITE_SUPABASE_ANON_KEY as string | undefined;

export const isSupabaseConfigured = Boolean(supabaseUrl && supabaseAnonKey);

export const supabase = isSupabaseConfigured
  ? createClient(supabaseUrl!, supabaseAnonKey!)
  : null;

interface DbCameraRow {
  id: string;
  name: string;
  device_model: string;
  pairing_code: string;
  lens: 'belakang' | 'depan';
  status: 'live' | 'low-light' | 'offline';
  quality: '720p' | '480p' | '360p';
  battery: number;
  is_charging: boolean;
  temperature: number;
  network_label: string;
  network_type: 'wifi' | 'cellular';
  last_event_text: string;
  drive_auto: boolean;
  low_light_enabled: boolean;
  flashlight_enabled: boolean;
  audio_enabled: boolean;
  zoom: number;
  preview_image: string;
}

interface DbEventRow {
  id: string;
  camera_id: string;
  camera_name: string;
  title: string;
  subtitle: string;
  type: 'video' | 'photo';
  trigger: 'motion' | 'manual';
  timestamp: string;
  date_label: string;
  resolution: string;
  duration_sec: number;
  duration_label: string;
  sync_status: 'DRIVE' | 'LOKAL';
  thumbnail: string;
}

export function mapDbCameraToApp(row: DbCameraRow): CameraDevice {
  return {
    id: row.id,
    name: row.name,
    deviceModel: row.device_model,
    lens: row.lens,
    status: row.status,
    quality: row.quality,
    battery: row.battery,
    isCharging: row.is_charging,
    temperature: row.temperature,
    networkLabel: row.network_label,
    networkType: row.network_type,
    lastEventText: row.last_event_text,
    driveAuto: row.drive_auto,
    lowLightEnabled: row.low_light_enabled,
    flashlightEnabled: row.flashlight_enabled,
    audioEnabled: row.audio_enabled,
    zoom: Number(row.zoom) || 1,
    previewImage: row.preview_image,
  };
}

export function mapAppCameraToDb(cam: CameraDevice, pairingCode = 'CBK-0000'): DbCameraRow {
  return {
    id: cam.id,
    name: cam.name,
    device_model: cam.deviceModel,
    pairing_code: pairingCode,
    lens: cam.lens,
    status: cam.status,
    quality: cam.quality,
    battery: cam.battery,
    is_charging: cam.isCharging,
    temperature: cam.temperature,
    network_label: cam.networkLabel,
    network_type: cam.networkType,
    last_event_text: cam.lastEventText,
    drive_auto: cam.driveAuto,
    low_light_enabled: cam.lowLightEnabled,
    flashlight_enabled: cam.flashlightEnabled,
    audio_enabled: cam.audioEnabled,
    zoom: cam.zoom,
    preview_image: cam.previewImage,
  };
}

export function mapDbEventToApp(row: DbEventRow): EventClip {
  return {
    id: row.id,
    cameraId: row.camera_id,
    cameraName: row.camera_name,
    title: row.title,
    subtitle: row.subtitle,
    type: row.type,
    trigger: row.trigger,
    timestamp: row.timestamp,
    dateLabel: row.date_label,
    resolution: row.resolution,
    durationSec: row.duration_sec,
    durationLabel: row.duration_label,
    syncStatus: row.sync_status,
    thumbnail: row.thumbnail,
  };
}

export function mapAppEventToDb(clip: EventClip): DbEventRow {
  return {
    id: clip.id,
    camera_id: clip.cameraId,
    camera_name: clip.cameraName,
    title: clip.title,
    subtitle: clip.subtitle,
    type: clip.type,
    trigger: clip.trigger,
    timestamp: clip.timestamp,
    date_label: clip.dateLabel,
    resolution: clip.resolution,
    duration_sec: clip.durationSec,
    duration_label: clip.durationLabel,
    sync_status: clip.syncStatus,
    thumbnail: clip.thumbnail,
  };
}

export async function fetchCamerasFromSupabase(): Promise<{
  cameras: CameraDevice[] | null;
  error: string | null;
}> {
  if (!supabase) return { cameras: null, error: 'Supabase belum dikonfigurasi' };
  const { data, error } = await supabase
    .from('cameras')
    .select('*')
    .order('updated_at', { ascending: false });

  if (error) {
    return { cameras: null, error: error.message };
  }
  return {
    cameras: (data as DbCameraRow[]).map(mapDbCameraToApp),
    error: null,
  };
}

export async function upsertCameraToSupabase(
  cam: CameraDevice,
  pairingCode = 'CBK-0000'
): Promise<boolean> {
  if (!supabase) return false;
  const { error } = await supabase
    .from('cameras')
    .upsert(mapAppCameraToDb(cam, pairingCode), { onConflict: 'id' });
  return !error;
}

export async function deleteCameraFromSupabase(id: string): Promise<boolean> {
  if (!supabase) return false;
  const { error } = await supabase.from('cameras').delete().eq('id', id);
  return !error;
}

export async function fetchEventsFromSupabase(): Promise<{
  events: EventClip[] | null;
  error: string | null;
}> {
  if (!supabase) return { events: null, error: 'Supabase belum dikonfigurasi' };
  const { data, error } = await supabase
    .from('events')
    .select('*')
    .order('created_at', { ascending: false });

  if (error) {
    return { events: null, error: error.message };
  }
  return {
    events: (data as DbEventRow[]).map(mapDbEventToApp),
    error: null,
  };
}

export async function insertEventToSupabase(clip: EventClip): Promise<boolean> {
  if (!supabase) return false;
  const { error } = await supabase
    .from('events')
    .upsert(mapAppEventToDb(clip), { onConflict: 'id' });
  return !error;
}

export async function deleteEventFromSupabase(id: string): Promise<boolean> {
  if (!supabase) return false;
  const { error } = await supabase.from('events').delete().eq('id', id);
  return !error;
}

export async function signInWithEmail(
  email: string,
  password: string
): Promise<{ error: string | null }> {
  if (!supabase) return { error: 'Supabase belum dikonfigurasi' };
  const { error } = await supabase.auth.signInWithPassword({ email, password });
  return { error: error ? error.message : null };
}

export async function signUpWithEmail(
  email: string,
  password: string
): Promise<{ error: string | null; needsConfirmation: boolean }> {
  if (!supabase) return { error: 'Supabase belum dikonfigurasi', needsConfirmation: false };
  const { data, error } = await supabase.auth.signUp({ email, password });
  if (error) return { error: error.message, needsConfirmation: false };
  return { error: null, needsConfirmation: !data.session };
}

export async function signOutUser(): Promise<void> {
  if (!supabase) return;
  await supabase.auth.signOut();
}
