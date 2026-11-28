import { useState } from 'react';
import { getProjectFileByPath } from '../data/projectFiles';

const PERMISSION_MATRIX = [
  {
    resource: '/videos/{videoId} (PUBLISHED)',
    guest: 'Read & Watch',
    viewer: 'Read, View +1, Atomic Like',
    owner: 'Full Create / Edit / Publish / Delete',
  },
  {
    resource: '/videos/{videoId} (DRAFT / UNLISTED)',
    guest: 'Denied',
    viewer: 'Denied',
    owner: 'Full Read & Write',
  },
  {
    resource: 'Storage: /videos/{videoId}/720p.mp4 & 1080p.mp4',
    guest: 'Stream Published Only',
    viewer: 'Stream Published Only',
    owner: 'Upload (video/mp4 ≤ 500MB) & Delete',
  },
  {
    resource: 'Storage: /thumbnails/{videoId}/*',
    guest: 'Read Published Only',
    viewer: 'Read Published Only',
    owner: 'Upload (image/* ≤ 10MB) & Delete',
  },
  {
    resource: '/videos/{videoId}/comments/{commentId}',
    guest: 'Read Published Only',
    viewer: 'Create & Delete Own',
    owner: 'Read & Moderate / Delete Any',
  },
  {
    resource: '/users/{uid} & watchHistory',
    guest: 'Denied',
    viewer: 'Own UID Only (PII Isolated)',
    owner: 'Own UID Only',
  },
  {
    resource: '/config/admin',
    guest: 'Denied',
    viewer: 'Denied',
    owner: 'Read Own Match · Client Write Always Denied',
  },
];

export function SecurityRulesView() {
  const [activeTab, setActiveTab] = useState<'firestore' | 'storage' | 'script'>('firestore');

  const fileMap = {
    firestore: getProjectFileByPath('firebase/firestore.rules'),
    storage: getProjectFileByPath('firebase/storage.rules'),
    script: getProjectFileByPath('firebase/set-owner-claim.mjs'),
  };

  const activeFile = fileMap[activeTab];

  return (
    <div className="space-y-8">
      {/* Backend Authorization Matrix */}
      <div className="border border-[#242424] rounded-xl overflow-hidden bg-[#111111]">
        <div className="px-6 py-4 border-b border-[#242424] bg-[#141414]">
          <h2 className="font-display text-lg font-bold text-white">
            Zero-Trust Firebase Backend Authorization Matrix
          </h2>
          <p className="text-sm text-[#9E9E9E] mt-1">
            Client-side UI controls are convenience only. Every privilege boundary below is enforced directly on Firebase servers.
          </p>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-[#242424] text-xs font-medium text-[#8A8A8A] bg-[#0E0E0E]">
                <th className="py-3 px-6">Firebase Resource Path</th>
                <th className="py-3 px-4">Guest</th>
                <th className="py-3 px-4">Signed-In Viewer</th>
                <th className="py-3 px-6">Single Authorized Owner</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1D1D1D] text-xs">
              {PERMISSION_MATRIX.map((row) => (
                <tr key={row.resource} className="hover:bg-[#161616]">
                  <td className="py-3.5 px-6 font-mono text-white">{row.resource}</td>
                  <td className="py-3.5 px-4 text-[#9E9E9E]">{row.guest}</td>
                  <td className="py-3.5 px-4 text-[#D4D4D4]">{row.viewer}</td>
                  <td className="py-3.5 px-6 text-[#E50914] font-medium">{row.owner}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Live Rules Code Inspector */}
      <div className="border border-[#242424] rounded-xl overflow-hidden bg-[#111111]">
        <div className="px-5 py-3 border-b border-[#242424] flex flex-wrap items-center justify-between gap-3 bg-[#141414]">
          <div className="flex items-center gap-1 p-1 bg-[#0A0A0A] rounded-lg border border-[#242424]">
            {[
              { id: 'firestore' as const, label: 'firebase/firestore.rules' },
              { id: 'storage' as const, label: 'firebase/storage.rules' },
              { id: 'script' as const, label: 'firebase/set-owner-claim.mjs' },
            ].map((tab) => (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`px-3 py-1.5 rounded-md text-xs font-mono transition-colors whitespace-nowrap ${
                  activeTab === tab.id
                    ? 'bg-[#E50914] text-white'
                    : 'text-[#9E9E9E] hover:text-white'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>
          <span className="text-xs font-mono text-[#7A7A7A]">
            Deploy via firebase deploy --only firestore:rules,storage
          </span>
        </div>

        <div className="overflow-auto max-h-[520px] p-4 bg-[#0B0B0B]">
          <pre className="font-mono text-xs leading-6 text-[#E6E6E6]">
            {(activeFile?.content ?? '').split('\n').map((line, idx) => (
              <div key={idx} className="flex">
                <span className="w-10 shrink-0 text-right pr-4 select-none text-[#555555] tabular-nums">
                  {idx + 1}
                </span>
                <span className="whitespace-pre">{line || ' '}</span>
              </div>
            ))}
          </pre>
        </div>
      </div>
    </div>
  );
}
