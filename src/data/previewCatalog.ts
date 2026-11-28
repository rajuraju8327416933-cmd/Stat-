export type PreviewScreenId =
  | 'splash'
  | 'home'
  | 'explore'
  | 'search'
  | 'player'
  | 'history'
  | 'profile'
  | 'admin_login'
  | 'admin_dashboard'
  | 'upload_video';

export interface PreviewComment {
  id: string;
  authorName: string;
  text: string;
  createdAtLabel: string;
}

export interface PreviewVideo {
  id: string;
  title: string;
  description: string;
  category: string;
  creatorName: string;
  thumbnailUrl: string;
  durationSec: number;
  status: 'PUBLISHED' | 'DRAFT';
  viewCount: number;
  likeCount: number;
  has720p: boolean;
  has1080p: boolean;
  tags: string[];
  localObjectUrl?: string;
}

export interface PreviewHistoryItem {
  videoId: string;
  progressSec: number;
  watchedLabel: string;
}

export const PREVIEW_CATEGORIES = [
  'All',
  'Featured',
  'Cinema',
  'Music',
  'Sports',
  'Documentary',
  'Technology',
];

export const SCREEN_KOTLIN_MAP: Record<
  PreviewScreenId,
  { label: string; index: string; screenFile: string; viewModelFile: string; summary: string }
> = {
  splash: {
    label: 'Splash Screen',
    index: '01',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/SplashScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/navigation/VideoStarNavGraph.kt',
    summary: 'Animated VideoStar launch emblem routing cleanly to Home via Navigation Compose.',
  },
  home: {
    label: 'Home Screen',
    index: '02',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/HomeScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/HomeViewModel.kt',
    summary: 'Published video feed with category filtering, 16:9 thumbnails, 1080p tags, and AdMob test banner.',
  },
  explore: {
    label: 'Explore Screen',
    index: '03',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/ExploreScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/ExploreViewModel.kt',
    summary: 'Ranked trending catalog ordered by Firestore viewCount with category drill-down.',
  },
  search: {
    label: 'Search Screen',
    index: '04',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/SearchScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/SearchViewModel.kt',
    summary: 'Debounced keyword and category search across published videos with recent query history.',
  },
  player: {
    label: 'Video Player Screen',
    index: '05',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/VideoPlayerScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/VideoPlayerViewModel.kt',
    summary: 'Android Media3 ExoPlayer with MP4 720p/1080p stream swap, fullscreen rotation, atomic likes, comments, share intent, and AdMob test banner.',
  },
  history: {
    label: 'Watch History',
    index: '06',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/WatchHistoryScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/HistoryViewModel.kt',
    summary: 'Private per-user watch history isolated under /users/{uid}/watchHistory with resume progress bars.',
  },
  profile: {
    label: 'User Profile',
    index: '07',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/ProfileScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/ProfileViewModel.kt',
    summary: 'Firebase Authentication viewer account management, default resolution selector, and Owner Portal entry.',
  },
  admin_login: {
    label: 'Admin Login',
    index: '08',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/AdminLoginScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/AdminViewModel.kt',
    summary: 'Verifies Firebase ID Token custom claim (`ownerAdmin: true`) and read-only `/config/admin` document.',
  },
  admin_dashboard: {
    label: 'Admin Dashboard',
    index: '09',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/AdminDashboardScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/ui/viewmodel/AdminViewModel.kt',
    summary: 'Owner-only studio with catalog stats, publish/draft toggle, edit launcher, and permanent Firestore + Storage deletion.',
  },
  upload_video: {
    label: 'Upload Video Screen',
    index: '10',
    screenFile: 'app/src/main/java/com/videostar/app/ui/screens/UploadVideoScreen.kt',
    viewModelFile: 'app/src/main/java/com/videostar/app/data/repository/VideoRepository.kt',
    summary: 'Owner-only MP4 (720p HD & 1080p Full HD) + thumbnail Cloud Storage uploader with progress indicator and publish toggle.',
  },
};

export const INITIAL_PREVIEW_VIDEOS: PreviewVideo[] = [
  {
    id: 'vid_tokyo_night_rig',
    title: 'Shooting Wet Neon Streets on Anamorphic Prime Lenses',
    description:
      'Behind the scenes on a rain-soaked night shoot in Shinjuku. Comparing 720p and 1080p Full HD MP4 mastering workflows for low-light handheld cinema rigs.',
    category: 'Cinema',
    creatorName: 'VideoStar Originals',
    thumbnailUrl: '/src/assets/images/thumb_cinema_camera_1795853480981.jpg',
    durationSec: 842,
    status: 'PUBLISHED',
    viewCount: 148200,
    likeCount: 11420,
    has720p: true,
    has1080p: true,
    tags: ['cinema', 'camera', 'tokyo', 'anamorphic'],
  },
  {
    id: 'vid_iceland_ridges',
    title: 'Volcanic Basalt Ridges: Aerial Crossing of the Highlands',
    description:
      'Captured across 140 kilometers of central Iceland volcanic ridges at twilight. Mastered in crisp 1080p Full HD with ambient field recordings.',
    category: 'Documentary',
    creatorName: 'VideoStar Originals',
    thumbnailUrl: '/src/assets/images/thumb_mountain_drone_1795853482055.jpg',
    durationSec: 1125,
    status: 'PUBLISHED',
    viewCount: 284900,
    likeCount: 24310,
    has720p: true,
    has1080p: true,
    tags: ['iceland', 'aerial', 'documentary', 'nature'],
  },
  {
    id: 'vid_analog_booth',
    title: 'Patching Warm Basslines on Semi-Modular Analog Synths',
    description:
      'Inside the vocal and synth booth breaking down signal routing, condenser mic placement, and tape saturation for dark electronic film scores.',
    category: 'Music',
    creatorName: 'VideoStar Originals',
    thumbnailUrl: '/src/assets/images/thumb_studio_audio_1795853481789.jpg',
    durationSec: 634,
    status: 'PUBLISHED',
    viewCount: 91400,
    likeCount: 7850,
    has720p: true,
    has1080p: true,
    tags: ['music', 'synthesizer', 'audio', 'studio'],
  },
  {
    id: 'vid_endurance_gt',
    title: 'Twilight Stint: Inside a 24-Hour GT Endurance Pit Wall',
    description:
      'Trackside telemetry, tire degradation calls, and twilight apex passes from the pit wall during a six-hour endurance qualifying run.',
    category: 'Sports',
    creatorName: 'VideoStar Originals',
    thumbnailUrl: '/src/assets/images/thumb_motorsport_track_1795853483736.jpg',
    durationSec: 968,
    status: 'PUBLISHED',
    viewCount: 196500,
    likeCount: 16200,
    has720p: true,
    has1080p: true,
    tags: ['motorsport', 'racing', 'sports', 'endurance'],
  },
  {
    id: 'vid_draft_color_grade',
    title: 'Draft Preview: HDR to Rec.709 Color Grading Pipeline',
    description:
      'Owner-only draft video invisible to regular viewers under firestore.rules until published.',
    category: 'Technology',
    creatorName: 'VideoStar Originals',
    thumbnailUrl: '/src/assets/images/thumb_cinema_camera_1795853480981.jpg',
    durationSec: 510,
    status: 'DRAFT',
    viewCount: 0,
    likeCount: 0,
    has720p: true,
    has1080p: true,
    tags: ['color', 'editing', 'draft'],
  },
];

export const INITIAL_COMMENTS: Record<string, PreviewComment[]> = {
  vid_tokyo_night_rig: [
    {
      id: 'c1',
      authorName: 'Aarav Mehta',
      text: 'The 1080p bitrate holds up remarkably well on the wet street reflections.',
      createdAtLabel: '2h ago',
    },
    {
      id: 'c2',
      authorName: 'Maya Lin',
      text: 'Clean framing and audio mix. Would love a breakdown of the follow-focus setup.',
      createdAtLabel: '5h ago',
    },
  ],
  vid_iceland_ridges: [
    {
      id: 'c3',
      authorName: 'Jonas Berg',
      text: 'Incredible contrast between the basalt rock and snowline at dusk.',
      createdAtLabel: '1d ago',
    },
  ],
};

export function formatDuration(sec: number): string {
  const mins = Math.floor(sec / 60);
  const rem = sec % 60;
  return `${String(mins).padStart(2, '0')}:${String(rem).padStart(2, '0')}`;
}

export function formatViews(views: number): string {
  if (views >= 1_000_000) return `${(views / 1_000_000).toFixed(1)}M views`;
  if (views >= 1_000) return `${(views / 1_000).toFixed(1)}K views`;
  return `${views} views`;
}
