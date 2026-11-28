import { useState } from 'react';
import { Check, Copy, Download } from 'lucide-react';
import { ANDROID_PROJECT_FILES } from '../data/projectFiles';
import { downloadVideoStarZip } from '../utils/zipExport';

interface SetupStep {
  number: string;
  title: string;
  detail: string;
  command?: string;
}

const SETUP_STEPS: SetupStep[] = [
  {
    number: '01',
    title: 'Register com.videostar.app in Firebase Console',
    detail:
      'Create a Firebase project, add an Android app with package name com.videostar.app, download google-services.json, and save it to app/google-services.json. Enable Email/Password Authentication, Cloud Firestore, and Cloud Storage.',
  },
  {
    number: '02',
    title: 'Deploy Owner-Only Firestore & Storage Rules',
    detail:
      'Deploy firebase/firestore.rules, firebase/firestore.indexes.json, and firebase/storage.rules so normal viewers can only stream PUBLISHED videos and only the single Owner Admin can upload, edit, publish, or delete.',
    command: 'firebase deploy --only firestore:rules,firestore:indexes,storage',
  },
  {
    number: '03',
    title: 'Provision the Single Authorized Owner Account',
    detail:
      'Create your owner account in Firebase Authentication, copy its UID, and run the included Admin SDK bootstrap script locally with your service account credentials to grant custom claim ownerAdmin: true and write /config/admin.',
    command:
      'export GOOGLE_APPLICATION_CREDENTIALS="/path/to/service-account.json"\nnode firebase/set-owner-claim.mjs <OWNER_UID> <OWNER_EMAIL>',
  },
  {
    number: '04',
    title: 'Optional Local Firebase Emulator Development',
    detail:
      'To test auth, Firestore rules, and MP4 uploads offline without connecting to a live project, flip videostar.useFirebaseEmulator=true in gradle.properties and start the local emulators.',
    command: 'firebase emulators:start --only auth,firestore,storage',
  },
  {
    number: '05',
    title: 'Configure Google AdMob (Test Mode Ready)',
    detail:
      'AndroidManifest.xml and app/build.gradle.kts use official Google AdMob Test App and Unit IDs (ca-app-pub-3940256099942544~3347511713) so development builds never risk invalid traffic. Swap in your real AdMob IDs only for Play Store release builds.',
  },
  {
    number: '06',
    title: 'Build & Install APK (Android Studio or GitHub Actions)',
    detail:
      'Download the ZIP below and either open it in Android Studio (JDK 17) to install directly to your phone, or push it to GitHub where .github/workflows/build-apk.yml automatically compiles a downloadable VideoStar-debug.apk.',
    command: './gradlew assembleDebug',
  },
];

export function SetupGuideView() {
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const copyCommand = async (id: string, text: string) => {
    try {
      await navigator.clipboard.writeText(text);
      setCopiedId(id);
      setTimeout(() => setCopiedId(null), 1600);
    } catch {
      // Ignore clipboard failure
    }
  };

  return (
    <div className="space-y-6">
      <div className="p-6 rounded-xl bg-[#141414] border border-[#2A2A2A] flex flex-col md:flex-row md:items-center justify-between gap-5">
        <div>
          <h2 className="font-display text-xl font-bold text-white">
            Download &amp; Install on Android
          </h2>
          <p className="text-sm text-[#B3B3B3] mt-2 leading-relaxed max-w-3xl">
            Browser sandboxes cannot compile APKs or push apps directly to a phone. Download the complete native Android Kotlin project ZIP below—including <span className="font-mono text-white">.github/workflows/build-apk.yml</span> for one-click cloud APK builds on GitHub Actions or local installation via Android Studio.
          </p>
        </div>
        <button
          onClick={() => downloadVideoStarZip(ANDROID_PROJECT_FILES)}
          className="px-5 py-3 rounded-lg bg-[#E50914] hover:bg-[#C70812] text-xs font-semibold text-white whitespace-nowrap shrink-0 inline-flex items-center gap-2 transition-colors self-start md:self-center"
        >
          <Download className="w-4 h-4" />
          <span>Download Project ZIP</span>
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
        {SETUP_STEPS.map((step) => (
          <div
            key={step.number}
            className="p-6 rounded-xl bg-[#111111] border border-[#242424] flex flex-col justify-between gap-4"
          >
            <div>
              <p className="text-xs font-mono text-[#E50914] font-semibold">{step.number}.</p>
              <h3 className="font-display text-base font-bold text-white mt-1">{step.title}</h3>
              <p className="text-sm text-[#A8A8A8] mt-2 leading-relaxed">{step.detail}</p>
            </div>

            {step.command && (
              <div className="rounded-lg bg-[#0A0A0A] border border-[#242424] p-3 flex items-start justify-between gap-3">
                <pre className="font-mono text-xs text-[#E6E6E6] overflow-x-auto whitespace-pre-wrap">
                  {step.command}
                </pre>
                <button
                  onClick={() => copyCommand(step.number, step.command!)}
                  className="p-1.5 rounded bg-[#1A1A1A] hover:bg-[#262626] text-[#C8C8C8] shrink-0"
                  aria-label="Copy command"
                >
                  {copiedId === step.number ? (
                    <Check className="w-3.5 h-3.5 text-[#22C55E]" />
                  ) : (
                    <Copy className="w-3.5 h-3.5" />
                  )}
                </button>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
