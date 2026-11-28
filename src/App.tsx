import { useState } from 'react';
import { Code2, Download, Play } from 'lucide-react';
import { AndroidSimulator } from './components/AndroidSimulator';
import { SecurityRulesView } from './components/SecurityRulesView';
import { SetupGuideView } from './components/SetupGuideView';
import { SourceExplorer } from './components/SourceExplorer';
import { PreviewScreenId, SCREEN_KOTLIN_MAP } from './data/previewCatalog';
import { ANDROID_PROJECT_FILES } from './data/projectFiles';
import { downloadVideoStarZip } from './utils/zipExport';

type WorkspaceTab = 'preview' | 'source' | 'security' | 'setup';

const SCREEN_LIST = Object.entries(SCREEN_KOTLIN_MAP) as [
  PreviewScreenId,
  (typeof SCREEN_KOTLIN_MAP)[PreviewScreenId]
][];

export default function App() {
  const [activeTab, setActiveTab] = useState<WorkspaceTab>('preview');
  const [activeScreen, setActiveScreen] = useState<PreviewScreenId>('home');
  const [simulatedRole, setSimulatedRole] = useState<'VIEWER' | 'OWNER_ADMIN'>('VIEWER');
  const [selectedSourcePath, setSelectedSourcePath] = useState<string>(
    'app/src/main/java/com/videostar/app/ui/screens/VideoPlayerScreen.kt'
  );

  const openFileInExplorer = (filePath: string) => {
    setSelectedSourcePath(filePath);
    setActiveTab('source');
  };

  const activeScreenMeta = SCREEN_KOTLIN_MAP[activeScreen];

  return (
    <div className="min-h-screen bg-[#0A0A0A] text-white flex flex-col">
      {/* Strict 3-Zone Top Bar Contract */}
      <header className="sticky top-0 z-30 bg-[#0A0A0A]/95 backdrop-blur border-b border-[#222222]">
        <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between gap-8">
          {/* Zone 1: Single-line Brand Wordmark */}
          <button
            onClick={() => setActiveTab('preview')}
            className="font-display text-xl font-extrabold tracking-tight text-white whitespace-nowrap shrink-0 flex items-center gap-2"
          >
            <span className="w-6 h-6 rounded-md bg-[#E50914] inline-flex items-center justify-center">
              <Play className="w-3.5 h-3.5 text-white fill-white ml-0.5" />
            </span>
            VideoStar
          </button>

          {/* Zone 2: 4 Clean Single-Line Nav Links */}
          <nav className="hidden md:flex items-center gap-7 text-sm font-medium">
            {[
              { id: 'preview' as const, label: 'Android Preview' },
              { id: 'source' as const, label: 'Kotlin Source' },
              { id: 'security' as const, label: 'Security Rules' },
              { id: 'setup' as const, label: 'APK Setup' },
            ].map((item) => (
              <button
                key={item.id}
                onClick={() => setActiveTab(item.id)}
                className={`whitespace-nowrap shrink-0 py-1 transition-colors border-b-2 ${
                  activeTab === item.id
                    ? 'text-white border-[#E50914]'
                    : 'text-[#9E9E9E] border-transparent hover:text-white'
                }`}
              >
                {item.label}
              </button>
            ))}
          </nav>

          {/* Zone 3: 1 Primary Action */}
          <button
            onClick={() => downloadVideoStarZip(ANDROID_PROJECT_FILES)}
            className="px-4 py-2 rounded-lg bg-[#E50914] hover:bg-[#C70812] text-xs font-semibold text-white whitespace-nowrap shrink-0 transition-colors inline-flex items-center gap-2"
          >
            <Download className="w-3.5 h-3.5" />
            <span>Download Android ZIP</span>
          </button>
        </div>

        {/* Compact Mobile Navigation Row */}
        <div className="md:hidden px-4 pb-2.5 flex items-center gap-2 overflow-x-auto">
          {[
            { id: 'preview' as const, label: 'Preview' },
            { id: 'source' as const, label: 'Kotlin Source' },
            { id: 'security' as const, label: 'Rules' },
            { id: 'setup' as const, label: 'APK Setup' },
          ].map((item) => (
            <button
              key={item.id}
              onClick={() => setActiveTab(item.id)}
              className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap shrink-0 ${
                activeTab === item.id ? 'bg-[#E50914] text-white' : 'bg-[#161616] text-[#B3B3B3]'
              }`}
            >
              {item.label}
            </button>
          ))}
        </div>
      </header>

      {/* Main Content Container */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-6 py-8">
        {/* Clean Contextual Intro Bar */}
        <div className="flex flex-col lg:flex-row lg:items-end justify-between gap-4 pb-7 mb-8 border-b border-[#1E1E1E]">
          <div>
            <h1 className="font-display text-3xl sm:text-4xl font-extrabold tracking-tight text-white">
              VideoStar Native Android Project
            </h1>
            <p className="text-sm text-[#9E9E9E] mt-2 font-mono">
              com.videostar.app · Kotlin 2.1 · Jetpack Compose Material 3 · Media3 ExoPlayer · Firebase &amp; AdMob Test Mode ·{' '}
              <span className="tabular-nums text-white">{ANDROID_PROJECT_FILES.length} native files</span>
            </p>
          </div>
          <p className="text-xs text-[#8A8A8A] max-w-md lg:text-right">
            Interactive simulator mirrors the native Compose screens locally; real Kotlin, Gradle, and Firebase rules live in the project tree.
          </p>
        </div>

        {/* VIEW 1: INTERACTIVE ANDROID PREVIEW */}
        {activeTab === 'preview' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 items-start">
            {/* Left: Interactive Android Device Simulator */}
            <div className="lg:col-span-5 flex justify-center">
              <AndroidSimulator
                activeScreen={activeScreen}
                onNavigateScreen={setActiveScreen}
                simulatedRole={simulatedRole}
                onRoleChange={setSimulatedRole}
              />
            </div>

            {/* Right: 10-Screen Navigator & MVVM Inspector */}
            <div className="lg:col-span-7 space-y-6">
              {/* Active Screen Details */}
              <div className="p-6 rounded-xl bg-[#121212] border border-[#242424] space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <p className="text-xs font-mono text-[#E50914] font-semibold">
                      Screen {activeScreenMeta.index} of 10
                    </p>
                    <h2 className="font-display text-2xl font-bold text-white mt-0.5">
                      {activeScreenMeta.label}
                    </h2>
                  </div>

                  {/* Role Toggle for Testing Viewer vs Owner Restrictions */}
                  <div className="flex items-center gap-1 p-1 bg-[#0A0A0A] rounded-lg border border-[#242424]">
                    <button
                      onClick={() => setSimulatedRole('VIEWER')}
                      className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap ${
                        simulatedRole === 'VIEWER'
                          ? 'bg-white text-black'
                          : 'text-[#9E9E9E] hover:text-white'
                      }`}
                    >
                      Viewer Role
                    </button>
                    <button
                      onClick={() => setSimulatedRole('OWNER_ADMIN')}
                      className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap ${
                        simulatedRole === 'OWNER_ADMIN'
                          ? 'bg-[#E50914] text-white'
                          : 'text-[#9E9E9E] hover:text-white'
                      }`}
                    >
                      Owner Admin
                    </button>
                  </div>
                </div>

                <p className="text-sm text-[#B3B3B3] leading-relaxed">{activeScreenMeta.summary}</p>

                <div className="pt-2 flex flex-wrap items-center gap-3">
                  <button
                    onClick={() => openFileInExplorer(activeScreenMeta.screenFile)}
                    className="px-3.5 py-2 rounded-lg bg-[#1D1D1D] hover:bg-[#282828] text-xs font-mono text-white flex items-center gap-2 transition-colors"
                  >
                    <Code2 className="w-3.5 h-3.5 text-[#E50914]" />
                    <span>Open {activeScreenMeta.screenFile.split('/').pop()}</span>
                  </button>
                  <button
                    onClick={() => openFileInExplorer(activeScreenMeta.viewModelFile)}
                    className="px-3.5 py-2 rounded-lg bg-[#1D1D1D] hover:bg-[#282828] text-xs font-mono text-[#D4D4D4] hover:text-white flex items-center gap-2 transition-colors"
                  >
                    <Code2 className="w-3.5 h-3.5 text-[#9E9E9E]" />
                    <span>Open {activeScreenMeta.viewModelFile.split('/').pop()}</span>
                  </button>
                </div>
              </div>

              {/* All 10 Screens Direct Jump Grid */}
              <div className="p-6 rounded-xl bg-[#121212] border border-[#242424]">
                <h3 className="font-display text-base font-bold text-white mb-4">
                  Navigate All 10 Native Compose Screens
                </h3>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {SCREEN_LIST.map(([id, meta]) => {
                    const selected = activeScreen === id;
                    return (
                      <button
                        key={id}
                        onClick={() => {
                          if ((id === 'admin_dashboard' || id === 'upload_video') && simulatedRole !== 'OWNER_ADMIN') {
                            setSimulatedRole('OWNER_ADMIN');
                          }
                          setActiveScreen(id);
                        }}
                        className={`text-left px-3.5 py-3 rounded-lg border transition-colors flex items-center justify-between gap-2 ${
                          selected
                            ? 'bg-[#E50914] border-[#E50914] text-white'
                            : 'bg-[#0D0D0D] border-[#222222] text-[#D4D4D4] hover:border-[#3A3A3A] hover:text-white'
                        }`}
                      >
                        <span className="text-xs font-medium truncate">
                          <span className={`font-mono mr-2 ${selected ? 'text-white/80' : 'text-[#7A7A7A]'}`}>
                            {meta.index}.
                          </span>
                          {meta.label}
                        </span>
                        <span
                          className={`text-[10px] font-mono shrink-0 ${
                            selected ? 'text-white/90' : 'text-[#7A7A7A]'
                          }`}
                        >
                          {meta.screenFile.split('/').pop()}
                        </span>
                      </button>
                    );
                  })}
                </div>
              </div>
            </div>
          </div>
        )}

        {/* VIEW 2: FULL KOTLIN SOURCE EXPLORER */}
        {activeTab === 'source' && (
          <SourceExplorer
            selectedPath={selectedSourcePath}
            onSelectPath={setSelectedSourcePath}
          />
        )}

        {/* VIEW 3: FIREBASE SECURITY RULES */}
        {activeTab === 'security' && <SecurityRulesView />}

        {/* VIEW 4: MANUAL SETUP & APK GUIDE */}
        {activeTab === 'setup' && <SetupGuideView />}
      </main>

      <footer className="border-t border-[#1D1D1D] py-5 px-6 text-center text-xs text-[#7A7A7A]">
        VideoStar · Native Android Kotlin Project (com.videostar.app) · Firebase &amp; AdMob Development Configuration
      </footer>
    </div>
  );
}
