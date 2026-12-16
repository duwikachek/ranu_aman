export type AppMode = 'monitor' | 'kamera';

export type NavTab = 'kamera' | 'live' | 'kejadian' | 'pengaturan';

export type VideoQuality = '720p' | '480p' | '360p';

export type CameraLens = 'belakang' | 'depan';

export type CameraStatus = 'live' | 'low-light' | 'offline';

export interface CameraDevice {
  id: string;
  name: string;
  deviceModel: string;
  lens: CameraLens;
  status: CameraStatus;
  quality: VideoQuality;
  battery: number;
  isCharging: boolean;
  temperature: number;
  networkLabel: string;
  networkType: 'wifi' | 'cellular';
  lastEventText: string;
  driveAuto: boolean;
  lowLightEnabled: boolean;
  flashlightEnabled: boolean;
  audioEnabled: boolean;
  zoom: number;
  previewImage: string;
}

export interface EventClip {
  id: string;
  cameraId: string;
  cameraName: string;
  title: string;
  subtitle: string;
  type: 'video' | 'photo';
  trigger: 'motion' | 'manual';
  timestamp: string;
  dateLabel: string;
  resolution: string;
  durationSec: number;
  durationLabel: string;
  syncStatus: 'DRIVE' | 'LOKAL';
  thumbnail: string;
}

export interface SystemSettings {
  googleEmail: string;
  driveAutoUpload: boolean;
  driveWifiOnly: boolean;
  videoQuality: VideoQuality;
  dataSaver: boolean;
  batterySaver: boolean;
  thermalAlert: boolean;
  autoStartBoot: boolean;
  motionNotifications: boolean;
  rtspEnabled: boolean;
  rtspPort: number;
  theme: 'dark' | 'light';
}

export interface DetectionSettings {
  motionEnabled: boolean;
  sensitivity: 'rendah' | 'sedang' | 'tinggi';
  cooldownSeconds: 15 | 30 | 60;
  captureFormat: 'video' | 'photo';
  clipDurationSeconds: number;
  storageUsedGb: number;
  storageQuotaGb: number;
}
