import { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Compass,
  Edit3,
  Eye,
  EyeOff,
  History,
  Home,
  Lock,
  LogOut,
  Maximize2,
  Minimize2,
  Pause,
  Play,
  Search,
  Send,
  Share2,
  Shield,
  ThumbsUp,
  Trash2,
  Upload,
  User,
  X,
} from 'lucide-react';
import {
  formatDuration,
  formatViews,
  INITIAL_COMMENTS,
  INITIAL_PREVIEW_VIDEOS,
  PREVIEW_CATEGORIES,
  PreviewComment,
  PreviewHistoryItem,
  PreviewScreenId,
  PreviewVideo,
} from '../data/previewCatalog';

interface AndroidSimulatorProps {
  activeScreen: PreviewScreenId;
  onNavigateScreen: (screen: PreviewScreenId) => void;
  simulatedRole: 'VIEWER' | 'OWNER_ADMIN';
  onRoleChange: (role: 'VIEWER' | 'OWNER_ADMIN') => void;
}

export function AndroidSimulator({
  activeScreen,
  onNavigateScreen,
  simulatedRole,
  onRoleChange,
}: AndroidSimulatorProps) {
  const [videos, setVideos] = useState<PreviewVideo[]>(INITIAL_PREVIEW_VIDEOS);
  const [commentsByVideo, setCommentsByVideo] = useState<Record<string, PreviewComment[]>>(INITIAL_COMMENTS);
  const [likedIds, setLikedIds] = useState<Record<string, boolean>>({});
  const [history, setHistory] = useState<PreviewHistoryItem[]>([
    { videoId: 'vid_tokyo_night_rig', progressSec: 340, watchedLabel: 'Today' },
    { videoId: 'vid_iceland_ridges', progressSec: 690, watchedLabel: 'Yesterday' },
  ]);

  const [homeCategory, setHomeCategory] = useState('All');
  const [exploreCategory, setExploreCategory] = useState('All');
  const [searchQuery, setSearchQuery] = useState('');
  const [searchCategory, setSearchCategory] = useState('All');
  const [recentSearches, setRecentSearches] = useState<string[]>(['Cinema', 'Iceland', 'Synthesizer']);

  const [selectedVideoId, setSelectedVideoId] = useState<string>(INITIAL_PREVIEW_VIDEOS[0].id);
  const [quality, setQuality] = useState<'720p' | '1080p'>('1080p');
  const [isPlaying, setIsPlaying] = useState(true);
  const [playbackSec, setPlaybackSec] = useState(14);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [commentDraft, setCommentDraft] = useState('');
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const [viewerSignedIn, setViewerSignedIn] = useState(true);
  const [viewerEmail, setViewerEmail] = useState('viewer@videostar.dev');
  const [viewerName, setViewerName] = useState('Jordan Patel');
  const [preferredQuality, setPreferredQuality] = useState<'720p' | '1080p'>('1080p');

  // Admin Login state
  const [adminEmail, setAdminEmail] = useState('owner@videostar.app');
  const [adminPassword, setAdminPassword] = useState('••••••••••••');
  const [adminError, setAdminError] = useState<string | null>(null);

  // Upload / Edit state
  const [editingVideoId, setEditingVideoId] = useState<string | null>(null);
  const [uploadTitle, setUploadTitle] = useState('');
  const [uploadDesc, setUploadDesc] = useState('');
  const [uploadCategory, setUploadCategory] = useState('Cinema');
  const [uploadDuration, setUploadDuration] = useState('240');
  const [uploadPublish, setUploadPublish] = useState(true);
  const [uploadMp4Name, setUploadMp4Name] = useState<string | null>(null);
  const [uploadMp4Url, setUploadMp4Url] = useState<string | undefined>(undefined);
  const [uploadThumbUrl, setUploadThumbUrl] = useState<string>(INITIAL_PREVIEW_VIDEOS[0].thumbnailUrl);

  const videoRef = useRef<HTMLVideoElement | null>(null);

  const showToast = (msg: string) => {
    setToastMessage(msg);
    setTimeout(() => setToastMessage((cur) => (cur === msg ? null : cur)), 2400);
  };

  // Auto-advance splash screen in preview
  useEffect(() => {
    if (activeScreen !== 'splash') return;
    const timer = setTimeout(() => onNavigateScreen('home'), 1500);
    return () => clearTimeout(timer);
  }, [activeScreen, onNavigateScreen]);

  // Simulated ExoPlayer timer when no real local MP4 object URL is attached
  const activeVideo = useMemo(
    () => videos.find((v) => v.id === selectedVideoId) ?? videos[0],
    [videos, selectedVideoId]
  );

  useEffect(() => {
    if (activeScreen !== 'player' || !isPlaying || activeVideo?.localObjectUrl) return;
    const interval = setInterval(() => {
      setPlaybackSec((prev) => {
        if (!activeVideo) return prev;
        return prev >= activeVideo.durationSec ? 0 : prev + 1;
      });
    }, 1000);
    return () => clearInterval(interval);
  }, [activeScreen, isPlaying, activeVideo]);

  const publishedVideos = useMemo(
    () => videos.filter((v) => v.status === 'PUBLISHED'),
    [videos]
  );

  const openVideo = (videoId: string) => {
    setSelectedVideoId(videoId);
    setQuality(preferredQuality);
    setPlaybackSec(0);
    setIsPlaying(true);
    setVideos((prev) =>
      prev.map((v) => (v.id === videoId ? { ...v, viewCount: v.viewCount + 1 } : v))
    );
    if (viewerSignedIn) {
      setHistory((prev) => [
        { videoId, progressSec: 18, watchedLabel: 'Just now' },
        ...prev.filter((h) => h.videoId !== videoId),
      ]);
    }
    onNavigateScreen('player');
  };

  const handleToggleLike = (videoId: string) => {
    if (!viewerSignedIn) {
      showToast('Sign in on Profile to like videos');
      return;
    }
    const alreadyLiked = !!likedIds[videoId];
    setLikedIds((prev) => ({ ...prev, [videoId]: !alreadyLiked }));
    setVideos((prev) =>
      prev.map((v) =>
        v.id === videoId
          ? { ...v, likeCount: Math.max(0, v.likeCount + (alreadyLiked ? -1 : 1)) }
          : v
      )
    );
  };

  const handlePostComment = () => {
    if (!commentDraft.trim() || !activeVideo) return;
    if (!viewerSignedIn) {
      showToast('Sign in on Profile to post comments');
      return;
    }
    const nextComment: PreviewComment = {
      id: `c_${Date.now()}`,
      authorName: simulatedRole === 'OWNER_ADMIN' ? 'VideoStar Owner' : viewerName,
      text: commentDraft.trim(),
      createdAtLabel: 'Just now',
    };
    setCommentsByVideo((prev) => ({
      ...prev,
      [activeVideo.id]: [nextComment, ...(prev[activeVideo.id] ?? [])],
    }));
    setCommentDraft('');
  };

  const handleOpenUpload = (videoToEdit?: PreviewVideo) => {
    if (videoToEdit) {
      setEditingVideoId(videoToEdit.id);
      setUploadTitle(videoToEdit.title);
      setUploadDesc(videoToEdit.description);
      setUploadCategory(videoToEdit.category);
      setUploadDuration(String(videoToEdit.durationSec));
      setUploadPublish(videoToEdit.status === 'PUBLISHED');
      setUploadThumbUrl(videoToEdit.thumbnailUrl);
      setUploadMp4Url(videoToEdit.localObjectUrl);
      setUploadMp4Name(videoToEdit.localObjectUrl ? 'Local MP4 attached' : '1080p.mp4');
    } else {
      setEditingVideoId(null);
      setUploadTitle('');
      setUploadDesc('');
      setUploadCategory('Cinema');
      setUploadDuration('240');
      setUploadPublish(true);
      setUploadThumbUrl(INITIAL_PREVIEW_VIDEOS[0].thumbnailUrl);
      setUploadMp4Url(undefined);
      setUploadMp4Name(null);
    }
    onNavigateScreen('upload_video');
  };

  const handleSaveUpload = () => {
    if (simulatedRole !== 'OWNER_ADMIN') {
      showToast('Rejected by firestore.rules: isOwnerAdmin() required');
      return;
    }
    if (uploadTitle.trim().length < 2) {
      showToast('Enter a title (at least 2 characters)');
      return;
    }

    const durationNum = Math.max(10, parseInt(uploadDuration, 10) || 180);
    if (editingVideoId) {
      setVideos((prev) =>
        prev.map((v) =>
          v.id === editingVideoId
            ? {
                ...v,
                title: uploadTitle.trim(),
                description: uploadDesc.trim(),
                category: uploadCategory,
                durationSec: durationNum,
                status: uploadPublish ? 'PUBLISHED' : 'DRAFT',
                thumbnailUrl: uploadThumbUrl,
                localObjectUrl: uploadMp4Url ?? v.localObjectUrl,
              }
            : v
        )
      );
      showToast('Video updated in preview catalog');
    } else {
      const newVideo: PreviewVideo = {
        id: `vid_${Date.now()}`,
        title: uploadTitle.trim(),
        description: uploadDesc.trim() || 'Uploaded via VideoStar Owner Studio.',
        category: uploadCategory,
        creatorName: 'VideoStar Originals',
        thumbnailUrl: uploadThumbUrl,
        durationSec: durationNum,
        status: uploadPublish ? 'PUBLISHED' : 'DRAFT',
        viewCount: 0,
        likeCount: 0,
        has720p: true,
        has1080p: true,
        tags: [uploadCategory.toLowerCase()],
        localObjectUrl: uploadMp4Url,
      };
      setVideos((prev) => [newVideo, ...prev]);
      showToast(uploadPublish ? 'Video published to Home feed' : 'Saved as Owner draft');
    }
    onNavigateScreen('admin_dashboard');
  };

  const showBottomBar =
    activeScreen === 'home' ||
    activeScreen === 'explore' ||
    activeScreen === 'history' ||
    activeScreen === 'profile';

  const renderPlayerViewport = (fullscreenMode: boolean) => {
    if (!activeVideo) return null;
    const progressPct = Math.min(100, (playbackSec / Math.max(1, activeVideo.durationSec)) * 100);

    return (
      <div
        className={`relative bg-black overflow-hidden ${
          fullscreenMode ? 'w-full h-full flex items-center justify-center' : 'w-full aspect-video'
        }`}
      >
        {activeVideo.localObjectUrl ? (
          <video
            ref={videoRef}
            src={activeVideo.localObjectUrl}
            controls
            autoPlay
            className="w-full h-full object-contain bg-black"
          />
        ) : (
          <>
            <img
              src={activeVideo.thumbnailUrl}
              alt={activeVideo.title}
              referrerPolicy="no-referrer"
              className={`w-full h-full object-cover transition-transform duration-700 ${
                isPlaying ? 'scale-[1.03]' : 'scale-100 opacity-85'
              }`}
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/25 to-black/60" />

            {/* Top Player Controls */}
            <div className="absolute top-0 inset-x-0 p-2.5 flex items-center justify-between">
              <button
                onClick={() => {
                  if (fullscreenMode) {
                    setIsFullscreen(false);
                  } else {
                    onNavigateScreen('home');
                  }
                }}
                className="w-8 h-8 rounded-full bg-black/60 flex items-center justify-center text-white hover:bg-black/80"
                aria-label="Back"
              >
                <ArrowLeft className="w-4 h-4" />
              </button>

              <div className="flex items-center gap-1.5">
                <button
                  onClick={() => {
                    const next = quality === '1080p' ? '720p' : '1080p';
                    setQuality(next);
                    showToast(`Media3 ExoPlayer switched to ${next === '1080p' ? '1080p Full HD' : '720p HD'} MP4`);
                  }}
                  className="px-2.5 py-1 rounded bg-black/75 border border-white/15 text-[11px] font-mono text-white hover:border-[#E50914]"
                >
                  <span className="text-[#E50914] font-semibold mr-1">MP4</span>
                  {quality}
                </button>
                <button
                  onClick={() => setIsFullscreen(!fullscreenMode)}
                  className="w-8 h-8 rounded-full bg-black/60 flex items-center justify-center text-white hover:bg-black/80"
                  aria-label="Toggle fullscreen"
                >
                  {fullscreenMode ? <Minimize2 className="w-4 h-4" /> : <Maximize2 className="w-4 h-4" />}
                </button>
              </div>
            </div>

            {/* Center Play/Pause Button */}
            <button
              onClick={() => setIsPlaying((p) => !p)}
              className="absolute inset-0 m-auto w-12 h-12 rounded-full bg-[#E50914]/90 hover:bg-[#E50914] flex items-center justify-center text-white shadow-lg transition-transform active:scale-95"
              aria-label={isPlaying ? 'Pause' : 'Play'}
            >
              {isPlaying ? <Pause className="w-5 h-5" /> : <Play className="w-5 h-5 ml-0.5" />}
            </button>

            {/* Bottom Scrubber */}
            <div className="absolute bottom-0 inset-x-0 px-3 pb-2.5 pt-4">
              <div className="flex items-center justify-between text-[10px] font-mono tabular-nums text-white/90 mb-1.5">
                <span>{formatDuration(playbackSec)}</span>
                <span>{formatDuration(activeVideo.durationSec)}</span>
              </div>
              <input
                type="range"
                min={0}
                max={activeVideo.durationSec}
                value={playbackSec}
                onChange={(e) => setPlaybackSec(Number(e.target.value))}
                className="w-full accent-[#E50914] h-1 cursor-pointer"
                aria-label="Seek video"
              />
              <div className="w-full h-0.5 bg-white/20 rounded-full overflow-hidden -mt-2 pointer-events-none">
                <div className="h-full bg-[#E50914]" style={{ width: `${progressPct}%` }} />
              </div>
            </div>
          </>
        )}
      </div>
    );
  };

  return (
    <div className="relative flex flex-col items-center">
      {/* Fullscreen Playback Modal */}
      {isFullscreen && activeScreen === 'player' && (
        <div className="fixed inset-0 z-50 bg-black flex flex-col">
          {renderPlayerViewport(true)}
        </div>
      )}

      {/* Android Device Bezel */}
      <div className="w-full max-w-[392px] rounded-[36px] border-[6px] border-[#222222] bg-[#0A0A0A] shadow-2xl overflow-hidden flex flex-col h-[780px] relative">
        {/* Android Status Bar */}
        <div className="h-8 px-5 bg-[#0A0A0A] flex items-center justify-between text-[11px] font-mono tabular-nums text-[#B3B3B3] shrink-0">
          <span>12:00</span>
          <div className="w-16 h-3.5 bg-[#161616] rounded-full" />
          <span>5G · 100%</span>
        </div>

        {/* Toast Feedback */}
        {toastMessage && (
          <div className="absolute top-12 inset-x-4 z-30 bg-[#1F1F1F] border border-[#333333] text-white text-xs px-3 py-2 rounded-lg shadow-lg text-center">
            {toastMessage}
          </div>
        )}

        {/* Active Compose Screen Viewport */}
        <div className="flex-1 overflow-y-auto bg-[#0A0A0A] flex flex-col">
          {/* 1. SPLASH SCREEN */}
          {activeScreen === 'splash' && (
            <div className="flex-1 flex flex-col items-center justify-center bg-[#0A0A0A] px-6 text-center">
              <div className="w-16 h-16 rounded-2xl bg-[#E50914] flex items-center justify-center mb-4">
                <Play className="w-8 h-8 text-white fill-white ml-0.5" />
              </div>
              <h2 className="font-display text-3xl font-extrabold tracking-tight text-white">VideoStar</h2>
              <p className="text-xs text-[#9E9E9E] mt-1.5">HD & Full HD Streaming</p>
              <button
                onClick={() => onNavigateScreen('home')}
                className="mt-8 text-xs text-[#E50914] hover:underline"
              >
                Enter Home
              </button>
            </div>
          )}

          {/* 2. HOME SCREEN */}
          {activeScreen === 'home' && (
            <div className="flex flex-col pb-4">
              <div className="px-4 py-3 flex items-center justify-between border-b border-[#1F1F1F] sticky top-0 bg-[#0A0A0A]/95 backdrop-blur z-10">
                <div className="flex items-center gap-2">
                  <div className="w-6 h-6 rounded-md bg-[#E50914] flex items-center justify-center">
                    <Play className="w-3.5 h-3.5 text-white fill-white ml-0.5" />
                  </div>
                  <span className="font-display font-extrabold text-base text-white tracking-tight">VideoStar</span>
                </div>
                <div className="flex items-center gap-1">
                  <button
                    onClick={() => onNavigateScreen('search')}
                    className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                    aria-label="Search"
                  >
                    <Search className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => onNavigateScreen('profile')}
                    className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                    aria-label="Profile"
                  >
                    <User className="w-4 h-4" />
                  </button>
                </div>
              </div>

              {/* Category Filter Strip */}
              <div className="flex items-center gap-2 overflow-x-auto px-4 py-2.5">
                {PREVIEW_CATEGORIES.map((cat) => (
                  <button
                    key={cat}
                    onClick={() => setHomeCategory(cat)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap shrink-0 transition-colors ${
                      homeCategory === cat
                        ? 'bg-[#E50914] text-white'
                        : 'bg-[#191919] text-[#B3B3B3] hover:text-white'
                    }`}
                  >
                    {cat}
                  </button>
                ))}
              </div>

              {/* Published Feed */}
              <div className="divide-y divide-[#181818]">
                {publishedVideos
                  .filter((v) => homeCategory === 'All' || v.category === homeCategory)
                  .map((video) => (
                    <button
                      key={video.id}
                      onClick={() => openVideo(video.id)}
                      className="w-full text-left pb-4 focus:outline-none group"
                    >
                      <div className="relative aspect-video w-full bg-[#141414] overflow-hidden">
                        <img
                          src={video.thumbnailUrl}
                          alt={video.title}
                          referrerPolicy="no-referrer"
                          className="w-full h-full object-cover group-hover:scale-[1.02] transition-transform duration-300"
                        />
                        <div className="absolute bottom-2 right-2 px-1.5 py-0.5 rounded bg-black/85 text-[10px] font-mono tabular-nums flex items-center gap-1.5">
                          {video.has1080p && <span className="text-[#E50914] font-semibold">1080p</span>}
                          <span className="text-white">{formatDuration(video.durationSec)}</span>
                        </div>
                      </div>
                      <div className="px-4 pt-2.5">
                        <p className="text-sm font-semibold text-white leading-snug line-clamp-2">{video.title}</p>
                        <p className="text-xs text-[#9E9E9E] mt-1 font-mono tabular-nums">
                          {video.creatorName} · {video.category} · {formatViews(video.viewCount)}
                        </p>
                      </div>
                    </button>
                  ))}
              </div>

              {/* AdMob Test Banner */}
              <div className="mx-4 mt-3 p-2.5 rounded-lg bg-[#141414] border border-[#262626] text-center">
                <p className="text-[10px] font-mono text-[#7A7A7A]">Google AdMob Test Ad · Banner 320×50</p>
                <p className="text-xs text-[#B3B3B3] mt-0.5">ca-app-pub-3940256099942544/6300978111</p>
              </div>
            </div>
          )}

          {/* 3. EXPLORE SCREEN */}
          {activeScreen === 'explore' && (
            <div className="flex flex-col pb-4">
              <div className="px-4 py-3.5 flex items-center justify-between border-b border-[#1F1F1F]">
                <h2 className="font-display font-bold text-lg text-white">Explore</h2>
                <button
                  onClick={() => onNavigateScreen('search')}
                  className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                >
                  <Search className="w-4 h-4" />
                </button>
              </div>

              <div className="flex items-center gap-2 overflow-x-auto px-4 py-2.5">
                {PREVIEW_CATEGORIES.map((cat) => (
                  <button
                    key={cat}
                    onClick={() => setExploreCategory(cat)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap shrink-0 ${
                      exploreCategory === cat
                        ? 'bg-[#E50914] text-white'
                        : 'bg-[#191919] text-[#B3B3B3]'
                    }`}
                  >
                    {cat}
                  </button>
                ))}
              </div>

              <p className="px-4 pt-2 pb-1 text-xs font-semibold text-[#9E9E9E]">Trending on VideoStar</p>
              <div className="space-y-1">
                {[...publishedVideos]
                  .filter((v) => exploreCategory === 'All' || v.category === exploreCategory)
                  .sort((a, b) => b.viewCount - a.viewCount)
                  .map((video, idx) => (
                    <button
                      key={video.id}
                      onClick={() => openVideo(video.id)}
                      className="w-full text-left px-4 py-2 flex items-center gap-3 hover:bg-[#141414]"
                    >
                      <span
                        className={`font-mono text-sm font-bold tabular-nums w-6 ${
                          idx < 3 ? 'text-[#E50914]' : 'text-[#7A7A7A]'
                        }`}
                      >
                        {String(idx + 1).padStart(2, '0')}
                      </span>
                      <div className="w-28 aspect-video rounded-md overflow-hidden bg-[#141414] shrink-0 relative">
                        <img
                          src={video.thumbnailUrl}
                          alt={video.title}
                          referrerPolicy="no-referrer"
                          className="w-full h-full object-cover"
                        />
                        <span className="absolute bottom-1 right-1 px-1 py-0.5 rounded bg-black/80 text-[9px] font-mono text-white">
                          {formatDuration(video.durationSec)}
                        </span>
                      </div>
                      <div className="min-w-0 flex-1">
                        <p className="text-xs font-semibold text-white line-clamp-2">{video.title}</p>
                        <p className="text-[11px] text-[#8A8A8A] mt-1 font-mono tabular-nums">
                          {video.category} · {formatViews(video.viewCount)}
                        </p>
                      </div>
                    </button>
                  ))}
              </div>
            </div>
          )}

          {/* 4. SEARCH SCREEN */}
          {activeScreen === 'search' && (
            <div className="flex flex-col pb-4">
              <div className="px-2 py-2.5 flex items-center gap-2 border-b border-[#1F1F1F]">
                <button
                  onClick={() => onNavigateScreen('home')}
                  className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                >
                  <ArrowLeft className="w-4 h-4" />
                </button>
                <div className="relative flex-1">
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="Search VideoStar titles, tags..."
                    className="w-full bg-[#151515] border border-[#2B2B2B] rounded-lg px-3 py-2 text-xs text-white placeholder-[#7A7A7A] focus:outline-none focus:border-[#E50914]"
                  />
                  {searchQuery && (
                    <button
                      onClick={() => setSearchQuery('')}
                      className="absolute right-2 top-1/2 -translate-y-1/2 text-[#8A8A8A]"
                    >
                      <X className="w-3.5 h-3.5" />
                    </button>
                  )}
                </div>
              </div>

              <div className="flex items-center gap-2 overflow-x-auto px-4 py-2">
                {PREVIEW_CATEGORIES.map((cat) => (
                  <button
                    key={cat}
                    onClick={() => setSearchCategory(cat)}
                    className={`px-2.5 py-1 rounded-md text-xs whitespace-nowrap shrink-0 ${
                      searchCategory === cat
                        ? 'bg-[#E50914] text-white'
                        : 'bg-[#191919] text-[#B3B3B3]'
                    }`}
                  >
                    {cat}
                  </button>
                ))}
              </div>

              {!searchQuery && (
                <div className="px-4 py-2 border-b border-[#181818]">
                  <p className="text-[11px] text-[#7A7A7A] mb-1.5">Recent searches</p>
                  {recentSearches.map((term) => (
                    <button
                      key={term}
                      onClick={() => setSearchQuery(term)}
                      className="w-full py-1.5 text-left text-xs text-white flex items-center gap-2.5 hover:text-[#E50914]"
                    >
                      <History className="w-3.5 h-3.5 text-[#7A7A7A]" />
                      <span>{term}</span>
                    </button>
                  ))}
                </div>
              )}

              <div className="py-2 space-y-1">
                {publishedVideos
                  .filter((v) => searchCategory === 'All' || v.category === searchCategory)
                  .filter((v) => {
                    const q = searchQuery.trim().toLowerCase();
                    if (!q) return true;
                    return (
                      v.title.toLowerCase().includes(q) ||
                      v.description.toLowerCase().includes(q) ||
                      v.tags.some((t) => t.includes(q))
                    );
                  })
                  .map((video) => (
                    <button
                      key={video.id}
                      onClick={() => {
                        if (searchQuery.trim() && !recentSearches.includes(searchQuery.trim())) {
                          setRecentSearches((prev) => [searchQuery.trim(), ...prev].slice(0, 5));
                        }
                        openVideo(video.id);
                      }}
                      className="w-full text-left px-4 py-2 flex items-start gap-3 hover:bg-[#141414]"
                    >
                      <img
                        src={video.thumbnailUrl}
                        alt={video.title}
                        referrerPolicy="no-referrer"
                        className="w-28 aspect-video rounded-md object-cover shrink-0 bg-[#141414]"
                      />
                      <div className="min-w-0 flex-1">
                        <p className="text-xs font-semibold text-white line-clamp-2">{video.title}</p>
                        <p className="text-[11px] text-[#8A8A8A] mt-1 font-mono tabular-nums">
                          {video.category} · {formatViews(video.viewCount)}
                        </p>
                      </div>
                    </button>
                  ))}
              </div>
            </div>
          )}

          {/* 5. VIDEO PLAYER SCREEN */}
          {activeScreen === 'player' && activeVideo && (
            <div className="flex flex-col pb-6">
              {renderPlayerViewport(false)}

              <div className="p-4 space-y-3">
                <div>
                  <h2 className="font-display font-bold text-base text-white leading-snug">
                    {activeVideo.title}
                  </h2>
                  <p className="text-xs text-[#9E9E9E] mt-1 font-mono tabular-nums">
                    {activeVideo.creatorName} · {activeVideo.category} · {formatViews(activeVideo.viewCount)}
                  </p>
                </div>

                {/* Action Bar */}
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => handleToggleLike(activeVideo.id)}
                    className={`px-3 py-2 rounded-lg text-xs font-medium flex items-center gap-1.5 transition-colors ${
                      likedIds[activeVideo.id]
                        ? 'bg-[#E50914] text-white'
                        : 'bg-[#1C1C1C] text-white hover:bg-[#262626]'
                    }`}
                  >
                    <ThumbsUp className="w-3.5 h-3.5" />
                    <span className="font-mono tabular-nums">{activeVideo.likeCount.toLocaleString()}</span>
                  </button>

                  <button
                    onClick={() => showToast(`Shared "${activeVideo.title}" via Android Intent`)}
                    className="px-3 py-2 rounded-lg bg-[#1C1C1C] hover:bg-[#262626] text-xs font-medium text-white flex items-center gap-1.5"
                  >
                    <Share2 className="w-3.5 h-3.5" />
                    <span>Share</span>
                  </button>

                  <button
                    onClick={() => {
                      const next = quality === '1080p' ? '720p' : '1080p';
                      setQuality(next);
                      showToast(`Switched stream to ${next}`);
                    }}
                    className="px-3 py-2 rounded-lg bg-[#1C1C1C] hover:bg-[#262626] text-xs font-mono text-[#D4D4D4] ml-auto"
                  >
                    {quality === '1080p' ? '1080p Full HD' : '720p HD'}
                  </button>
                </div>

                {/* Description */}
                <div className="p-3 rounded-lg bg-[#141414] border border-[#242424]">
                  <p className="text-[11px] font-semibold text-white mb-1">Description</p>
                  <p className="text-xs text-[#B3B3B3] leading-relaxed">{activeVideo.description}</p>
                </div>

                {/* AdMob Test Banner */}
                <div className="p-2 rounded-lg bg-[#141414] border border-[#242424] text-center">
                  <p className="text-[10px] font-mono text-[#7A7A7A]">Google AdMob Test Ad · VideoPlayer Banner</p>
                </div>

                {/* Comments */}
                <div className="pt-2 border-t border-[#1E1E1E] space-y-2.5">
                  <p className="text-xs font-semibold text-white">
                    Comments ({(commentsByVideo[activeVideo.id] ?? []).length})
                  </p>
                  <div className="flex items-center gap-2">
                    <input
                      type="text"
                      value={commentDraft}
                      onChange={(e) => setCommentDraft(e.target.value)}
                      onKeyDown={(e) => e.key === 'Enter' && handlePostComment()}
                      placeholder="Add a public comment..."
                      className="flex-1 bg-[#141414] border border-[#2A2A2A] rounded-lg px-3 py-2 text-xs text-white placeholder-[#7A7A7A] focus:outline-none focus:border-[#E50914]"
                    />
                    <button
                      onClick={handlePostComment}
                      className="w-9 h-9 rounded-lg bg-[#E50914] flex items-center justify-center text-white shrink-0"
                      aria-label="Send comment"
                    >
                      <Send className="w-3.5 h-3.5" />
                    </button>
                  </div>

                  <div className="space-y-2.5">
                    {(commentsByVideo[activeVideo.id] ?? []).map((c) => (
                      <div key={c.id} className="text-xs">
                        <p className="font-semibold text-white">
                          {c.authorName} <span className="text-[#7A7A7A] font-normal ml-1">{c.createdAtLabel}</span>
                        </p>
                        <p className="text-[#B3B3B3] mt-0.5">{c.text}</p>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* 6. WATCH HISTORY SCREEN */}
          {activeScreen === 'history' && (
            <div className="flex flex-col pb-4">
              <div className="px-4 py-3.5 border-b border-[#1F1F1F]">
                <h2 className="font-display font-bold text-lg text-white">Watch History</h2>
              </div>

              {!viewerSignedIn ? (
                <div className="flex-1 flex flex-col items-center justify-center p-8 text-center">
                  <p className="text-sm font-semibold text-white">Sign in to sync watch history</p>
                  <p className="text-xs text-[#9E9E9E] mt-1">
                    Stored privately under /users/&#123;uid&#125;/watchHistory.
                  </p>
                  <button
                    onClick={() => onNavigateScreen('profile')}
                    className="mt-4 px-4 py-2 rounded-lg bg-[#E50914] text-xs font-semibold text-white"
                  >
                    Go to Profile
                  </button>
                </div>
              ) : history.length === 0 ? (
                <p className="p-8 text-center text-xs text-[#8A8A8A]">No watched videos yet.</p>
              ) : (
                <div className="py-2">
                  {history.map((item) => {
                    const video = videos.find((v) => v.id === item.videoId);
                    if (!video) return null;
                    const pct = Math.min(100, (item.progressSec / Math.max(1, video.durationSec)) * 100);
                    return (
                      <div
                        key={item.videoId}
                        className="px-4 py-2.5 flex items-center gap-3 hover:bg-[#141414]"
                      >
                        <button
                          onClick={() => openVideo(video.id)}
                          className="w-28 aspect-video rounded-md overflow-hidden bg-[#141414] shrink-0 relative"
                        >
                          <img
                            src={video.thumbnailUrl}
                            alt={video.title}
                            referrerPolicy="no-referrer"
                            className="w-full h-full object-cover"
                          />
                          <div className="absolute bottom-0 inset-x-0 h-1 bg-white/20">
                            <div className="h-full bg-[#E50914]" style={{ width: `${pct}%` }} />
                          </div>
                        </button>
                        <button onClick={() => openVideo(video.id)} className="min-w-0 flex-1 text-left">
                          <p className="text-xs font-semibold text-white line-clamp-2">{video.title}</p>
                          <p className="text-[11px] text-[#8A8A8A] mt-1">
                            {video.category} · {item.watchedLabel}
                          </p>
                        </button>
                        <button
                          onClick={() => setHistory((prev) => prev.filter((h) => h.videoId !== item.videoId))}
                          className="p-2 text-[#7A7A7A] hover:text-[#E50914]"
                          aria-label="Remove item"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}

          {/* 7. USER PROFILE SCREEN */}
          {activeScreen === 'profile' && (
            <div className="flex flex-col pb-6">
              <div className="px-4 py-3.5 border-b border-[#1F1F1F]">
                <h2 className="font-display font-bold text-lg text-white">Profile</h2>
              </div>

              <div className="p-4 space-y-4">
                {viewerSignedIn ? (
                  <div className="p-4 rounded-xl bg-[#141414] border border-[#242424] space-y-3">
                    <div className="flex items-center gap-3">
                      <div className="w-11 h-11 rounded-full bg-[#E50914] flex items-center justify-center font-display font-bold text-white">
                        {viewerName.slice(0, 1).toUpperCase()}
                      </div>
                      <div className="min-w-0">
                        <p className="text-sm font-semibold text-white truncate">
                          {simulatedRole === 'OWNER_ADMIN' ? 'VideoStar Owner' : viewerName}
                        </p>
                        <p className="text-xs text-[#9E9E9E] truncate">
                          {simulatedRole === 'OWNER_ADMIN' ? adminEmail : viewerEmail}
                        </p>
                        <p className="text-[11px] mt-0.5 text-[#E50914]">
                          {simulatedRole === 'OWNER_ADMIN' ? 'Authorized Owner Admin' : 'Standard Viewer'}
                        </p>
                      </div>
                    </div>
                    <button
                      onClick={() => {
                        setViewerSignedIn(false);
                        onRoleChange('VIEWER');
                      }}
                      className="w-full py-2 rounded-lg border border-[#2E2E2E] text-xs font-medium text-white hover:bg-[#1E1E1E]"
                    >
                      Sign Out
                    </button>
                  </div>
                ) : (
                  <div className="p-4 rounded-xl bg-[#141414] border border-[#242424] space-y-3">
                    <p className="text-sm font-semibold text-white">Sign in to VideoStar</p>
                    <input
                      type="text"
                      value={viewerName}
                      onChange={(e) => setViewerName(e.target.value)}
                      placeholder="Display Name"
                      className="w-full bg-[#0A0A0A] border border-[#2A2A2A] rounded-lg px-3 py-2 text-xs text-white"
                    />
                    <input
                      type="email"
                      value={viewerEmail}
                      onChange={(e) => setViewerEmail(e.target.value)}
                      placeholder="Email"
                      className="w-full bg-[#0A0A0A] border border-[#2A2A2A] rounded-lg px-3 py-2 text-xs text-white"
                    />
                    <button
                      onClick={() => setViewerSignedIn(true)}
                      className="w-full py-2.5 rounded-lg bg-[#E50914] text-xs font-semibold text-white"
                    >
                      Sign In
                    </button>
                  </div>
                )}

                {/* Preferred Resolution */}
                <div className="p-4 rounded-xl bg-[#141414] border border-[#242424] space-y-2.5">
                  <p className="text-xs font-semibold text-white">Default Playback Quality</p>
                  <div className="grid grid-cols-2 gap-2">
                    {(['720p', '1080p'] as const).map((q) => (
                      <button
                        key={q}
                        onClick={() => setPreferredQuality(q)}
                        className={`py-2 rounded-lg text-xs font-medium ${
                          preferredQuality === q
                            ? 'bg-[#E50914] text-white'
                            : 'bg-[#1D1D1D] text-[#B3B3B3]'
                        }`}
                      >
                        {q === '1080p' ? '1080p Full HD' : '720p HD'}
                      </button>
                    ))}
                  </div>
                </div>

                {/* Owner Admin Portal Entry */}
                <button
                  onClick={() =>
                    onNavigateScreen(simulatedRole === 'OWNER_ADMIN' ? 'admin_dashboard' : 'admin_login')
                  }
                  className="w-full text-left p-4 rounded-xl bg-[#141414] border border-[#2A2A2A] hover:border-[#E50914] flex items-center gap-3 transition-colors"
                >
                  <Shield className="w-5 h-5 text-[#E50914] shrink-0" />
                  <div>
                    <p className="text-xs font-semibold text-white">
                      {simulatedRole === 'OWNER_ADMIN' ? 'Open Owner Studio Dashboard' : 'Owner Admin Portal'}
                    </p>
                    <p className="text-[11px] text-[#8A8A8A] mt-0.5">
                      Single authorized owner · Enforced by Firebase rules
                    </p>
                  </div>
                </button>
              </div>
            </div>
          )}

          {/* 8. ADMIN LOGIN SCREEN */}
          {activeScreen === 'admin_login' && (
            <div className="flex flex-col pb-6">
              <div className="px-2 py-2.5 flex items-center gap-2 border-b border-[#1F1F1F]">
                <button
                  onClick={() => onNavigateScreen('profile')}
                  className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                >
                  <ArrowLeft className="w-4 h-4" />
                </button>
                <h2 className="font-display font-bold text-base text-white">Owner Admin Login</h2>
              </div>

              <div className="p-4 space-y-4">
                <div className="p-3 rounded-xl bg-[#141414] border border-[#242424] flex items-start gap-2.5">
                  <Lock className="w-4 h-4 text-[#E50914] shrink-0 mt-0.5" />
                  <p className="text-xs text-[#B3B3B3] leading-relaxed">
                    In production, Firebase verifies custom claim <span className="font-mono text-white">ownerAdmin: true</span> and <span className="font-mono text-white">/config/admin</span>. In this local preview, use <span className="font-mono text-white">owner@videostar.app</span> to test the Owner Studio.
                  </p>
                </div>

                <div className="space-y-3">
                  <div>
                    <label className="text-[11px] text-[#9E9E9E] block mb-1">Owner Email</label>
                    <input
                      type="email"
                      value={adminEmail}
                      onChange={(e) => {
                        setAdminEmail(e.target.value);
                        setAdminError(null);
                      }}
                      className="w-full bg-[#141414] border border-[#2B2B2B] rounded-lg px-3 py-2.5 text-xs text-white focus:outline-none focus:border-[#E50914]"
                    />
                  </div>
                  <div>
                    <label className="text-[11px] text-[#9E9E9E] block mb-1">Owner Password</label>
                    <input
                      type="password"
                      value={adminPassword}
                      onChange={(e) => {
                        setAdminPassword(e.target.value);
                        setAdminError(null);
                      }}
                      className="w-full bg-[#141414] border border-[#2B2B2B] rounded-lg px-3 py-2.5 text-xs text-white focus:outline-none focus:border-[#E50914]"
                    />
                  </div>
                </div>

                {adminError && <p className="text-xs text-[#E50914]">{adminError}</p>}

                <button
                  onClick={() => {
                    if (adminEmail.trim().toLowerCase() !== 'owner@videostar.app') {
                      setAdminError(
                        'Access denied by backend policy: account lacks ownerAdmin custom claim.'
                      );
                      return;
                    }
                    onRoleChange('OWNER_ADMIN');
                    setViewerSignedIn(true);
                    setAdminError(null);
                    onNavigateScreen('admin_dashboard');
                  }}
                  className="w-full py-2.5 rounded-lg bg-[#E50914] hover:bg-[#C70812] text-xs font-semibold text-white transition-colors"
                >
                  Verify Owner & Sign In
                </button>
              </div>
            </div>
          )}

          {/* 9. ADMIN DASHBOARD SCREEN */}
          {activeScreen === 'admin_dashboard' && (
            <div className="flex flex-col pb-6">
              <div className="px-2 py-2.5 flex items-center justify-between border-b border-[#1F1F1F]">
                <div className="flex items-center gap-1.5">
                  <button
                    onClick={() => onNavigateScreen('profile')}
                    className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                  >
                    <ArrowLeft className="w-4 h-4" />
                  </button>
                  <h2 className="font-display font-bold text-base text-white">Owner Studio</h2>
                </div>
                <button
                  onClick={() => {
                    onRoleChange('VIEWER');
                    onNavigateScreen('home');
                  }}
                  className="w-9 h-9 rounded-full flex items-center justify-center text-[#9E9E9E] hover:text-white"
                  aria-label="Sign out admin"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              </div>

              {simulatedRole !== 'OWNER_ADMIN' ? (
                <div className="p-6 text-center space-y-3">
                  <p className="text-sm font-semibold text-white">Owner verification required</p>
                  <p className="text-xs text-[#9E9E9E]">
                    Normal viewers cannot access Owner Studio or write to /videos.
                  </p>
                  <button
                    onClick={() => onNavigateScreen('admin_login')}
                    className="px-4 py-2 rounded-lg bg-[#E50914] text-xs font-semibold text-white"
                  >
                    Open Admin Login
                  </button>
                </div>
              ) : (
                <div className="p-4 space-y-4">
                  <div className="grid grid-cols-3 gap-2">
                    <div className="p-2.5 rounded-lg bg-[#141414] border border-[#242424]">
                      <p className="text-[10px] text-[#8A8A8A]">Published</p>
                      <p className="text-lg font-mono font-bold tabular-nums text-white mt-0.5">
                        {videos.filter((v) => v.status === 'PUBLISHED').length}
                      </p>
                    </div>
                    <div className="p-2.5 rounded-lg bg-[#141414] border border-[#242424]">
                      <p className="text-[10px] text-[#8A8A8A]">Drafts</p>
                      <p className="text-lg font-mono font-bold tabular-nums text-white mt-0.5">
                        {videos.filter((v) => v.status !== 'PUBLISHED').length}
                      </p>
                    </div>
                    <div className="p-2.5 rounded-lg bg-[#141414] border border-[#242424]">
                      <p className="text-[10px] text-[#8A8A8A]">Views</p>
                      <p className="text-lg font-mono font-bold tabular-nums text-white mt-0.5">
                        {Math.round(videos.reduce((acc, v) => acc + v.viewCount, 0) / 1000)}K
                      </p>
                    </div>
                  </div>

                  <button
                    onClick={() => handleOpenUpload()}
                    className="w-full py-2.5 rounded-lg bg-[#E50914] hover:bg-[#C70812] text-xs font-semibold text-white flex items-center justify-center gap-2"
                  >
                    <Upload className="w-4 h-4" />
                    <span>Upload New Video (720p / 1080p)</span>
                  </button>

                  <div className="space-y-2.5">
                    {videos.map((video) => (
                      <div
                        key={video.id}
                        className="p-3 rounded-xl bg-[#141414] border border-[#242424] space-y-2.5"
                      >
                        <div className="flex items-center gap-2.5">
                          <img
                            src={video.thumbnailUrl}
                            alt={video.title}
                            referrerPolicy="no-referrer"
                            className="w-24 aspect-video rounded object-cover bg-black shrink-0"
                          />
                          <div className="min-w-0 flex-1">
                            <p className="text-xs font-semibold text-white line-clamp-2">{video.title}</p>
                            <p className="text-[11px] font-mono mt-1">
                              <span className={video.status === 'PUBLISHED' ? 'text-[#22C55E]' : 'text-[#F59E0B]'}>
                                {video.status}
                              </span>
                              <span className="text-[#7A7A7A]"> · {formatViews(video.viewCount)}</span>
                            </p>
                          </div>
                        </div>

                        <div className="flex items-center justify-end gap-1 pt-1 border-t border-[#1F1F1F]">
                          <button
                            onClick={() => openVideo(video.id)}
                            className="px-2.5 py-1 text-[11px] text-white hover:text-[#E50914]"
                          >
                            Watch
                          </button>
                          <button
                            onClick={() => {
                              setVideos((prev) =>
                                prev.map((v) =>
                                  v.id === video.id
                                    ? { ...v, status: v.status === 'PUBLISHED' ? 'DRAFT' : 'PUBLISHED' }
                                    : v
                                )
                              );
                              showToast(
                                video.status === 'PUBLISHED' ? 'Moved to Drafts' : 'Published to viewers'
                              );
                            }}
                            className="p-1.5 text-[#D4D4D4] hover:text-white"
                            title="Toggle Publish"
                          >
                            {video.status === 'PUBLISHED' ? (
                              <EyeOff className="w-3.5 h-3.5" />
                            ) : (
                              <Eye className="w-3.5 h-3.5" />
                            )}
                          </button>
                          <button
                            onClick={() => handleOpenUpload(video)}
                            className="p-1.5 text-[#D4D4D4] hover:text-white"
                            title="Edit video"
                          >
                            <Edit3 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => {
                              setVideos((prev) => prev.filter((v) => v.id !== video.id));
                              showToast('Deleted video from catalog');
                            }}
                            className="p-1.5 text-[#E50914] hover:opacity-80"
                            title="Delete video"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          {/* 10. UPLOAD / EDIT VIDEO SCREEN */}
          {activeScreen === 'upload_video' && (
            <div className="flex flex-col pb-6">
              <div className="px-2 py-2.5 flex items-center gap-2 border-b border-[#1F1F1F]">
                <button
                  onClick={() => onNavigateScreen('admin_dashboard')}
                  className="w-9 h-9 rounded-full flex items-center justify-center text-white hover:bg-[#1A1A1A]"
                >
                  <ArrowLeft className="w-4 h-4" />
                </button>
                <h2 className="font-display font-bold text-base text-white">
                  {editingVideoId ? 'Edit Video' : 'Upload Video'}
                </h2>
              </div>

              <div className="p-4 space-y-3.5">
                <div>
                  <label className="text-[11px] text-[#9E9E9E] block mb-1">Video Title</label>
                  <input
                    type="text"
                    value={uploadTitle}
                    onChange={(e) => setUploadTitle(e.target.value)}
                    placeholder="Enter video title..."
                    className="w-full bg-[#141414] border border-[#2B2B2B] rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-[#E50914]"
                  />
                </div>

                <div>
                  <label className="text-[11px] text-[#9E9E9E] block mb-1">Description</label>
                  <textarea
                    rows={3}
                    value={uploadDesc}
                    onChange={(e) => setUploadDesc(e.target.value)}
                    placeholder="Video notes, gear, chapters..."
                    className="w-full bg-[#141414] border border-[#2B2B2B] rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-[#E50914]"
                  />
                </div>

                <div className="grid grid-cols-2 gap-2.5">
                  <div>
                    <label className="text-[11px] text-[#9E9E9E] block mb-1">Category</label>
                    <select
                      value={uploadCategory}
                      onChange={(e) => setUploadCategory(e.target.value)}
                      className="w-full bg-[#141414] border border-[#2B2B2B] rounded-lg px-2.5 py-2 text-xs text-white"
                    >
                      {PREVIEW_CATEGORIES.filter((c) => c !== 'All').map((cat) => (
                        <option key={cat} value={cat}>
                          {cat}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label className="text-[11px] text-[#9E9E9E] block mb-1">Duration (sec)</label>
                    <input
                      type="number"
                      value={uploadDuration}
                      onChange={(e) => setUploadDuration(e.target.value)}
                      className="w-full bg-[#141414] border border-[#2B2B2B] rounded-lg px-3 py-2 text-xs font-mono text-white"
                    />
                  </div>
                </div>

                {/* Local MP4 picker for real browser playback test */}
                <div className="p-3 rounded-xl bg-[#141414] border border-[#242424] space-y-2">
                  <p className="text-xs font-semibold text-white">MP4 Stream Asset (720p / 1080p)</p>
                  <label className="block w-full py-2 px-3 rounded-lg border border-dashed border-[#3A3A3A] hover:border-[#E50914] text-center text-xs text-[#C8C8C8] cursor-pointer">
                    {uploadMp4Name ?? 'Select local .mp4 file to test playback'}
                    <input
                      type="file"
                      accept="video/mp4"
                      className="hidden"
                      onChange={(e) => {
                        const file = e.target.files?.[0];
                        if (file) {
                          setUploadMp4Name(file.name);
                          setUploadMp4Url(URL.createObjectURL(file));
                        }
                      }}
                    />
                  </label>
                </div>

                <div className="flex items-center justify-between p-3 rounded-xl bg-[#141414] border border-[#242424]">
                  <div>
                    <p className="text-xs font-semibold text-white">Publish Immediately</p>
                    <p className="text-[11px] text-[#8A8A8A]">
                      {uploadPublish ? 'Visible to all viewers' : 'Private owner draft'}
                    </p>
                  </div>
                  <button
                    onClick={() => setUploadPublish((p) => !p)}
                    className={`w-11 h-6 rounded-full transition-colors p-0.5 ${
                      uploadPublish ? 'bg-[#E50914]' : 'bg-[#333333]'
                    }`}
                    aria-label="Toggle publish immediately"
                  >
                    <div
                      className={`w-5 h-5 rounded-full bg-white transition-transform ${
                        uploadPublish ? 'translate-x-5' : 'translate-x-0'
                      }`}
                    />
                  </button>
                </div>

                <button
                  onClick={handleSaveUpload}
                  className="w-full py-2.5 rounded-lg bg-[#E50914] hover:bg-[#C70812] text-xs font-semibold text-white"
                >
                  {editingVideoId ? 'Save Changes' : 'Upload & Publish Video'}
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Bottom Material 3 Navigation Bar */}
        {showBottomBar && (
          <nav className="h-16 bg-[#0A0A0A] border-t border-[#1F1F1F] grid grid-cols-4 items-center shrink-0">
            {[
              { id: 'home' as const, label: 'Home', Icon: Home },
              { id: 'explore' as const, label: 'Explore', Icon: Compass },
              { id: 'history' as const, label: 'History', Icon: History },
              { id: 'profile' as const, label: 'Profile', Icon: User },
            ].map(({ id, label, Icon }) => {
              const active = activeScreen === id;
              return (
                <button
                  key={id}
                  onClick={() => onNavigateScreen(id)}
                  className={`flex flex-col items-center justify-center gap-1 h-full transition-colors ${
                    active ? 'text-[#E50914]' : 'text-[#808080] hover:text-white'
                  }`}
                >
                  <Icon className="w-5 h-5" />
                  <span className={`text-[10px] font-medium ${active ? 'text-white' : ''}`}>{label}</span>
                </button>
              );
            })}
          </nav>
        )}

        {/* Gesture Indicator */}
        <div className="h-4 bg-[#0A0A0A] flex items-center justify-center shrink-0">
          <div className="w-28 h-1 rounded-full bg-[#2E2E2E]" />
        </div>
      </div>
    </div>
  );
}
