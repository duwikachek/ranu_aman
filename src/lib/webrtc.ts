import { RealtimeChannel } from '@supabase/supabase-js';
import { supabase } from './supabase';

const RTC_CONFIG: RTCConfiguration = {
  iceServers: [
    { urls: 'stun:stun.l.google.com:19302' },
    { urls: 'stun:stun1.l.google.com:19302' },
  ],
};

export type SignalingState = 'idle' | 'connecting' | 'connected' | 'disconnected';

interface SignalPayload {
  from: 'camera' | 'monitor';
  type: 'ready' | 'offer' | 'answer' | 'ice';
  sdp?: RTCSessionDescriptionInit;
  candidate?: RTCIceCandidateInit;
}

/**
 * Broadcaster WebRTC (dipakai di Mode Kamera)
 */
export function startCameraBroadcast(
  roomCode: string,
  localStream: MediaStream,
  onStateChange: (state: SignalingState) => void
): () => void {
  if (!supabase) {
    onStateChange('idle');
    return () => {};
  }

  let pc: RTCPeerConnection | null = null;
  let channel: RealtimeChannel | null = null;

  const createPeer = () => {
    if (pc) pc.close();
    pc = new RTCPeerConnection(RTC_CONFIG);

    localStream.getTracks().forEach((track) => {
      pc?.addTrack(track, localStream);
    });

    pc.onicecandidate = (event) => {
      if (event.candidate && channel) {
        channel.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: {
            from: 'camera',
            type: 'ice',
            candidate: event.candidate.toJSON(),
          } satisfies SignalPayload,
        });
      }
    };

    pc.onconnectionstatechange = () => {
      if (!pc) return;
      if (pc.connectionState === 'connected') onStateChange('connected');
      else if (pc.connectionState === 'connecting') onStateChange('connecting');
      else if (pc.connectionState === 'failed' || pc.connectionState === 'disconnected') {
        onStateChange('disconnected');
      }
    };

    return pc;
  };

  onStateChange('connecting');
  channel = supabase.channel(`cambekas-rtc-${roomCode}`, {
    config: { broadcast: { self: false } },
  });

  channel
    .on('broadcast', { event: 'webrtc-signal' }, async ({ payload }) => {
      const msg = payload as SignalPayload;
      if (msg.from !== 'monitor') return;

      if (msg.type === 'ready') {
        const peer = createPeer();
        const offer = await peer.createOffer();
        await peer.setLocalDescription(offer);
        channel?.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: {
            from: 'camera',
            type: 'offer',
            sdp: offer,
          } satisfies SignalPayload,
        });
      } else if (msg.type === 'answer' && msg.sdp && pc) {
        await pc.setRemoteDescription(new RTCSessionDescription(msg.sdp));
      } else if (msg.type === 'ice' && msg.candidate && pc) {
        try {
          await pc.addIceCandidate(new RTCIceCandidate(msg.candidate));
        } catch {
          // Ignore stale ICE candidates
        }
      }
    })
    .subscribe((status) => {
      if (status === 'SUBSCRIBED') {
        channel?.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: { from: 'camera', type: 'ready' } satisfies SignalPayload,
        });
      }
    });

  return () => {
    if (pc) pc.close();
    if (channel) supabase?.removeChannel(channel);
    onStateChange('idle');
  };
}

/**
 * Viewer WebRTC (dipakai di Mode Monitor Live View)
 */
export function startMonitorViewer(
  roomCode: string,
  onRemoteStream: (stream: MediaStream) => void,
  onStateChange: (state: SignalingState) => void
): () => void {
  if (!supabase) {
    onStateChange('idle');
    return () => {};
  }

  let pc: RTCPeerConnection | null = null;
  let channel: RealtimeChannel | null = null;

  const ensurePeer = () => {
    if (pc) return pc;
    pc = new RTCPeerConnection(RTC_CONFIG);

    pc.ontrack = (event) => {
      if (event.streams && event.streams[0]) {
        onRemoteStream(event.streams[0]);
      }
    };

    pc.onicecandidate = (event) => {
      if (event.candidate && channel) {
        channel.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: {
            from: 'monitor',
            type: 'ice',
            candidate: event.candidate.toJSON(),
          } satisfies SignalPayload,
        });
      }
    };

    pc.onconnectionstatechange = () => {
      if (!pc) return;
      if (pc.connectionState === 'connected') onStateChange('connected');
      else if (pc.connectionState === 'connecting') onStateChange('connecting');
      else if (pc.connectionState === 'failed' || pc.connectionState === 'disconnected') {
        onStateChange('disconnected');
      }
    };

    return pc;
  };

  onStateChange('connecting');
  channel = supabase.channel(`cambekas-rtc-${roomCode}`, {
    config: { broadcast: { self: false } },
  });

  channel
    .on('broadcast', { event: 'webrtc-signal' }, async ({ payload }) => {
      const msg = payload as SignalPayload;
      if (msg.from !== 'camera') return;

      if (msg.type === 'ready') {
        channel?.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: { from: 'monitor', type: 'ready' } satisfies SignalPayload,
        });
      } else if (msg.type === 'offer' && msg.sdp) {
        const peer = ensurePeer();
        await peer.setRemoteDescription(new RTCSessionDescription(msg.sdp));
        const answer = await peer.createAnswer();
        await peer.setLocalDescription(answer);
        channel?.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: {
            from: 'monitor',
            type: 'answer',
            sdp: answer,
          } satisfies SignalPayload,
        });
      } else if (msg.type === 'ice' && msg.candidate && pc) {
        try {
          await pc.addIceCandidate(new RTCIceCandidate(msg.candidate));
        } catch {
          // Ignore stale ICE candidates
        }
      }
    })
    .subscribe((status) => {
      if (status === 'SUBSCRIBED') {
        channel?.send({
          type: 'broadcast',
          event: 'webrtc-signal',
          payload: { from: 'monitor', type: 'ready' } satisfies SignalPayload,
        });
      }
    });

  return () => {
    if (pc) pc.close();
    if (channel) supabase?.removeChannel(channel);
    onStateChange('idle');
  };
}
