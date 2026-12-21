import React, { useEffect, useState } from 'react';
import {
  INITIAL_CAMERAS,
  INITIAL_CLIPS,
  INITIAL_DETECTION_SETTINGS,
  INITIAL_SETTINGS,
} from './data/mockData';
import {
  AppMode,
  CameraDevice,
  DetectionSettings,
  EventClip,
  NavTab,
  SystemSettings,
} from './types';
import { Header } from './components/Header';
import { BottomNav } from './components/BottomNav';
import { QrPairingModal } from './components/QrPairingModal';
import { MonitorCamerasScreen } from './screens/MonitorCamerasScreen';
import { LiveViewScreen } from './screens/LiveViewScreen';
import { EventsGalleryScreen } from './screens/EventsGalleryScreen';
import { CameraModeScreen } from './screens/CameraModeScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { AuthScreen } from './screens/AuthScreen';
import {
  deleteCameraFromSupabase,
  deleteEventFromSupabase,
  fetchCamerasFromSupabase,
  fetchEventsFromSupabase,
  insertEventToSupabase,
  isSupabaseConfigured,
  signOutUser,
  supabase,
  upsertCameraToSupabase,
} from './lib/supabase';

export const App: React.FC = () => {
  const [appMode, setAppMode] = useState<AppMode>('monitor');
  const [activeTab, setActiveTab] = useState<NavTab>('kamera');
  const [showCameraHome, setShowCameraHome] = useState(false);

  const [cameras, setCameras] = useState<CameraDevice[]>(
    isSupabaseConfigured ? [] : INITIAL_CAMERAS
  );
  const [selectedCameraId, setSelectedCameraId] = useState<string>(
    isSupabaseConfigured ? '' : INITIAL_CAMERAS[0].id
  );
  const [clips, setClips] = useState<EventClip[]>(
    isSupabaseConfigured ? [] : INITIAL_CLIPS
  );
  const [settings, setSettings] = useState<SystemSettings>(INITIAL_SETTINGS);
  const [detection, setDetection] = useState<DetectionSettings>(INITIAL_DETECTION_SETTINGS);

  const [isQrOpen, setIsQrOpen] = useState(false);
  const [toast, setToast] = useState<string | null>(null);
  const [dbReady, setDbReady] = useState(false);
  const [authChecked, setAuthChecked] = useState(!isSupabaseConfigured);
  const [userEmail, setUserEmail] = useState<string | null>(null);

  // Listen to Supabase Auth session
  useEffect(() => {
    if (!isSupabaseConfigured || !supabase) return;

    supabase.auth.getSession().then(({ data }) => {
      setUserEmail(data.session?.user?.email ?? null);
      setAuthChecked(true);
    });

    const { data: listener } = supabase.auth.onAuthStateChange((_event, session) => {
      setUserEmail(session?.user?.email ?? null);
      setAuthChecked(true);
    });

    return () => {
      listener.subscription.unsubscribe();
    };
  }, []);

  // Sync initial data & Realtime changes from Supabase once logged in
  useEffect(() => {
    if (!isSupabaseConfigured || !supabase || !userEmail) return;

    let active = true;

    const loadInitial = async () => {
      const [camRes, evtRes] = await Promise.all([
        fetchCamerasFromSupabase(),
        fetchEventsFromSupabase(),
      ]);

      if (!active) return;

      if (!camRes.error && camRes.cameras) {
        setDbReady(true);
        setCameras(camRes.cameras);
        setSelectedCameraId(camRes.cameras[0]?.id ?? '');
      }

      if (!evtRes.error && evtRes.events) {
        setClips(evtRes.events);
      }
    };

    loadInitial();

    const channel = supabase
      .channel('cambekas-db-sync')
      .on(
        'postgres_changes',
        { event: '*', schema: 'public', table: 'cameras' },
        () => {
          fetchCamerasFromSupabase().then((res) => {
            if (active && res.cameras) {
              setCameras(res.cameras);
            }
          });
        }
      )
      .on(
        'postgres_changes',
        { event: '*', schema: 'public', table: 'events' },
        () => {
          fetchEventsFromSupabase().then((res) => {
            if (active && res.events) {
              setClips(res.events);
            }
          });
        }
      )
      .subscribe();

    return () => {
      active = false;
      supabase?.removeChannel(channel);
    };
  }, [userEmail]);

  useEffect(() => {
    const root = document.documentElement;
    if (settings.theme === 'dark') {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
  }, [settings.theme]);

  const showToast = (message: string) => {
    setToast(message);
    setTimeout(() => {
      setToast((current) => (current === message ? null : current));
    }, 2600);
  };

  const handleUpdateCamera = (id: string, patch: Partial<CameraDevice>) => {
    setCameras((prev) =>
      prev.map((cam) => {
        if (cam.id !== id) return cam;
        const updated = { ...cam, ...patch };
        if (dbReady) void upsertCameraToSupabase(updated);
        return updated;
      })
    );
  };

  const handleSelectCameraForLive = (id: string) => {
    setSelectedCameraId(id);
    setShowCameraHome(false);
    setActiveTab('live');
  };

  const handlePairCamera = (name: string, model: string, code: string) => {
    const newCam: CameraDevice = {
      id: `cam-${Date.now()}`,
      name,
      deviceModel: model,
      lens: 'belakang',
      status: 'live',
      quality: '480p',
      battery: 88,
      isCharging: true,
      temperature: 32,
      networkLabel: 'Wi-Fi',
      networkType: 'wifi',
      lastEventText: `Terhubung (${code})`,
      driveAuto: settings.driveAutoUpload,
      lowLightEnabled: false,
      flashlightEnabled: false,
      audioEnabled: true,
      zoom: 1,
      previewImage: INITIAL_CAMERAS[0].previewImage,
    };
    setCameras((prev) => [...prev, newCam]);
    if (dbReady) void upsertCameraToSupabase(newCam, code);
    showToast(`Kamera "${name}" berhasil ditautkan.`);
  };

  const handleCapturePhoto = (camera: CameraDevice) => {
    const now = new Date();
    const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')} WIB`;
    const newClip: EventClip = {
      id: `photo-${Date.now()}`,
      cameraId: camera.id,
      cameraName: camera.name,
      title: `${camera.name} — Foto HD`,
      subtitle: `15 Des 2026 · Foto Manual`,
      type: 'photo',
      trigger: 'manual',
      timestamp: timeStr,
      dateLabel: 'Hari Ini · 15 Des 2026',
      resolution: 'HD',
      durationSec: 0,
      durationLabel: 'FOTO',
      syncStatus: settings.driveAutoUpload ? 'DRIVE' : 'LOKAL',
      thumbnail: camera.previewImage,
    };
    setClips((prev) => [newClip, ...prev]);
    if (dbReady) void insertEventToSupabase(newClip);
    showToast(`Foto HD dari ${camera.name} tersimpan ke Galeri.`);
  };

  const handleSaveRecording = (camera: CameraDevice, durationSec: number) => {
    const now = new Date();
    const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')} WIB`;
    const m = String(Math.floor(durationSec / 60)).padStart(2, '0');
    const s = String(durationSec % 60).padStart(2, '0');
    const newClip: EventClip = {
      id: `rec-${Date.now()}`,
      cameraId: camera.id,
      cameraName: camera.name,
      title: `${camera.name} — Rekam Manual`,
      subtitle: '15 Des 2026 · Video Bersuara',
      type: 'video',
      trigger: 'manual',
      timestamp: timeStr,
      dateLabel: 'Hari Ini · 15 Des 2026',
      resolution: settings.videoQuality,
      durationSec,
      durationLabel: `${m}:${s}`,
      syncStatus: settings.driveAutoUpload ? 'DRIVE' : 'LOKAL',
      thumbnail: camera.previewImage,
    };
    setClips((prev) => [newClip, ...prev]);
    if (dbReady) void insertEventToSupabase(newClip);
    showToast(`Klip ${m}:${s} dari ${camera.name} tersimpan.`);
  };

  const handleDeleteClip = (id: string) => {
    setClips((prev) => prev.filter((c) => c.id !== id));
    if (dbReady) void deleteEventFromSupabase(id);
    showToast('Klip dihapus dari galeri.');
  };

  const handleShareClip = (clip: EventClip) => {
    showToast(`Tautan "${clip.title}" siap dibagikan.`);
  };

  const handleUnlinkDevice = () => {
    if (cameras.length > 0) {
      const removed = cameras[cameras.length - 1];
      setCameras((prev) => prev.slice(0, -1));
      if (dbReady) void deleteCameraFromSupabase(removed.id);
      if (selectedCameraId === removed.id) {
        setSelectedCameraId(cameras[0]?.id ?? '');
      }
      showToast(`Tautan "${removed.name}" diputuskan.`);
    } else {
      showToast('Belum ada kamera yang ditautkan.');
    }
  };

  const handleSelectNavTab = (tab: NavTab) => {
    setShowCameraHome(false);
    setActiveTab(tab);
  };

  if (isSupabaseConfigured && !authChecked) {
    return (
      <div className="min-h-screen w-full max-w-[390px] mx-auto bg-light-surface dark:bg-dark-surface flex items-center justify-center">
        <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
          Memeriksa sesi...
        </span>
      </div>
    );
  }

  if (isSupabaseConfigured && !userEmail) {
    return <AuthScreen />;
  }

  return (
    <div className="min-h-screen w-full max-w-[390px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col justify-between pb-[96px] border-x border-light-outline-variant/30 dark:border-dark-outline-variant/30">
      <Header
        onScanQr={() => setIsQrOpen(true)}
        modeLabel={
          showCameraHome
            ? 'MODE KAMERA · 24 JAM'
            : dbReady
              ? 'SUPABASE · REALTIME'
              : 'WEBRTC · E2EE'
        }
      />

      <main className="flex-1 px-page-margin pt-gutter-md flex flex-col">
        {showCameraHome ? (
          <CameraModeScreen
            onBackToMonitor={() => {
              setShowCameraHome(false);
              setAppMode('monitor');
              setActiveTab('kamera');
            }}
            detection={detection}
            onUpdateDetection={(patch) => setDetection((d) => ({ ...d, ...patch }))}
          />
        ) : activeTab === 'kamera' ? (
          <MonitorCamerasScreen
            appMode={appMode}
            onChangeMode={setAppMode}
            cameras={cameras}
            onSelectCamera={handleSelectCameraForLive}
            onOpenCameraHome={() => setShowCameraHome(true)}
            dataSaver={settings.dataSaver}
          />
        ) : activeTab === 'live' ? (
          <LiveViewScreen
            cameras={cameras}
            selectedCameraId={selectedCameraId}
            onSelectCamera={setSelectedCameraId}
            onUpdateCamera={handleUpdateCamera}
            onCapturePhoto={handleCapturePhoto}
            onSaveRecording={handleSaveRecording}
          />
        ) : activeTab === 'kejadian' ? (
          <EventsGalleryScreen
            clips={clips}
            cameras={cameras}
            onDeleteClip={handleDeleteClip}
            onShareClip={handleShareClip}
          />
        ) : (
          <SettingsScreen
            settings={settings}
            userEmail={userEmail}
            onUpdateSettings={(patch) => setSettings((s) => ({ ...s, ...patch }))}
            onUnlinkDevice={handleUnlinkDevice}
            onSignOut={
              isSupabaseConfigured
                ? () => {
                    void signOutUser();
                    setDbReady(false);
                  }
                : undefined
            }
          />
        )}
      </main>

      <BottomNav
        activeTab={activeTab}
        onSelectTab={handleSelectNavTab}
        unreadEventsCount={clips.length}
      />

      <QrPairingModal
        isOpen={isQrOpen}
        onClose={() => setIsQrOpen(false)}
        cameraCount={cameras.length}
        maxCameras={3}
        onPairCamera={handlePairCamera}
      />

      {/* Minimalist Toast Feedback */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-[92px] left-1/2 -translate-x-1/2 z-40 w-max max-w-[350px] px-gutter-md py-gutter-sm rounded-full bg-light-inverse-surface dark:bg-dark-inverse-surface text-light-inverse-on-surface dark:text-dark-inverse-on-surface font-label text-label-sm shadow-lg"
        >
          {toast}
        </div>
      )}
    </div>
  );
};

export default App;
