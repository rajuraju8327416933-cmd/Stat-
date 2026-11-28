import { useMemo, useState } from 'react';
import { Check, Copy, FileCode2, FolderOpen, Search } from 'lucide-react';
import { ANDROID_PROJECT_FILES, ProjectFileEntry } from '../data/projectFiles';

interface SourceExplorerProps {
  selectedPath: string;
  onSelectPath: (path: string) => void;
}

const GROUP_ORDER: ProjectFileEntry['group'][] = [
  'Gradle & Build',
  'Manifest & Res',
  'Kotlin Core & Data',
  'Kotlin ViewModels',
  'Kotlin Screens',
  'Firebase & Setup',
];

export function SourceExplorer({ selectedPath, onSelectPath }: SourceExplorerProps) {
  const [filterText, setFilterText] = useState('');
  const [copiedPath, setCopiedPath] = useState<string | null>(null);

  const filteredFiles = useMemo(() => {
    const q = filterText.trim().toLowerCase();
    if (!q) return ANDROID_PROJECT_FILES;
    return ANDROID_PROJECT_FILES.filter(
      (f) => f.path.toLowerCase().includes(q) || f.group.toLowerCase().includes(q)
    );
  }, [filterText]);

  const activeFile = useMemo(
    () => ANDROID_PROJECT_FILES.find((f) => f.path === selectedPath) ?? ANDROID_PROJECT_FILES[0],
    [selectedPath]
  );

  const lines = useMemo(() => (activeFile ? activeFile.content.split('\n') : []), [activeFile]);

  const handleCopy = async () => {
    if (!activeFile) return;
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopiedPath(activeFile.path);
      setTimeout(() => setCopiedPath(null), 1800);
    } catch {
      // Clipboard blocked in sandbox; ignore silently
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 border border-[#242424] rounded-xl overflow-hidden bg-[#111111] min-h-[700px]">
      {/* Left File Tree */}
      <aside className="lg:col-span-4 xl:col-span-3 border-b lg:border-b-0 lg:border-r border-[#242424] flex flex-col bg-[#0D0D0D]">
        <div className="p-4 border-b border-[#242424]">
          <div className="flex items-center justify-between mb-3">
            <span className="text-sm font-semibold text-white">Native Project Tree</span>
            <span className="text-xs font-mono tabular-nums text-[#8A8A8A]">
              {ANDROID_PROJECT_FILES.length} files
            </span>
          </div>
          <div className="relative">
            <Search className="w-4 h-4 text-[#7A7A7A] absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={filterText}
              onChange={(e) => setFilterText(e.target.value)}
              placeholder="Filter .kt, .kts, .rules..."
              className="w-full bg-[#161616] border border-[#2A2A2A] rounded-lg pl-9 pr-3 py-2 text-xs text-white placeholder-[#7A7A7A] focus:outline-none focus:border-[#E50914]"
            />
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-3 space-y-5 max-h-[640px]">
          {GROUP_ORDER.map((group) => {
            const items = filteredFiles.filter((f) => f.group === group);
            if (items.length === 0) return null;
            return (
              <div key={group}>
                <div className="flex items-center gap-2 px-2 mb-1.5 text-xs font-medium text-[#8A8A8A]">
                  <FolderOpen className="w-3.5 h-3.5 text-[#E50914]" />
                  <span>{group}</span>
                </div>
                <div className="space-y-0.5">
                  {items.map((file) => {
                    const isActive = activeFile?.path === file.path;
                    return (
                      <button
                        key={file.path}
                        onClick={() => onSelectPath(file.path)}
                        className={`w-full text-left px-2.5 py-2 rounded-lg text-xs flex items-center gap-2 transition-colors ${
                          isActive
                            ? 'bg-[#E50914] text-white font-medium'
                            : 'text-[#C8C8C8] hover:bg-[#1B1B1B] hover:text-white'
                        }`}
                        title={file.path}
                      >
                        <FileCode2 className="w-3.5 h-3.5 shrink-0 opacity-80" />
                        <span className="truncate font-mono">{file.name}</span>
                      </button>
                    );
                  })}
                </div>
              </div>
            );
          })}
        </div>
      </aside>

      {/* Right Code Viewer */}
      <section className="lg:col-span-8 xl:col-span-9 flex flex-col bg-[#111111]">
        {activeFile && (
          <>
            <div className="px-5 py-3.5 border-b border-[#242424] flex flex-wrap items-center justify-between gap-3 bg-[#141414]">
              <div className="min-w-0">
                <p className="text-xs font-mono text-white truncate">{activeFile.path}</p>
                <p className="text-xs text-[#8A8A8A] mt-0.5 font-mono tabular-nums">
                  {activeFile.group} · {lines.length} lines · {activeFile.language}
                </p>
              </div>
              <button
                onClick={handleCopy}
                className="px-3.5 py-2 rounded-lg bg-[#1F1F1F] hover:bg-[#2A2A2A] text-xs font-medium text-white flex items-center gap-2 transition-colors whitespace-nowrap shrink-0"
              >
                {copiedPath === activeFile.path ? (
                  <>
                    <Check className="w-3.5 h-3.5 text-[#22C55E]" />
                    <span>Copied</span>
                  </>
                ) : (
                  <>
                    <Copy className="w-3.5 h-3.5" />
                    <span>Copy Source</span>
                  </>
                )}
              </button>
            </div>

            <div className="flex-1 overflow-auto p-4 max-h-[640px] bg-[#0B0B0B]">
              <pre className="font-mono text-xs leading-6 text-[#E6E6E6]">
                {lines.map((line, i) => (
                  <div key={i} className="flex hover:bg-[#151515]">
                    <span className="w-11 shrink-0 select-none text-right pr-4 text-[#555555] tabular-nums">
                      {i + 1}
                    </span>
                    <span className="whitespace-pre">{line || ' '}</span>
                  </div>
                ))}
              </pre>
            </div>
          </>
        )}
      </section>
    </div>
  );
}
