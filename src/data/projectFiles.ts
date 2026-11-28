export interface ProjectFileEntry {
  path: string;
  name: string;
  group: 'Gradle & Build' | 'Manifest & Res' | 'Kotlin Core & Data' | 'Kotlin ViewModels' | 'Kotlin Screens' | 'Firebase & Setup';
  language: string;
  content: string;
}

const rawModules = import.meta.glob<string>(
  [
    '/settings.gradle.kts',
    '/build.gradle.kts',
    '/gradle.properties',
    '/gradle/libs.versions.toml',
    '/gradle/wrapper/gradle-wrapper.properties',
    '/.github/workflows/build-apk.yml',
    '/app/build.gradle.kts',
    '/app/proguard-rules.pro',
    '/app/google-services.json.template',
    '/app/src/main/AndroidManifest.xml',
    '/app/src/main/res/**/*.xml',
    '/app/src/main/java/**/*.kt',
    '/firebase/firestore.rules',
    '/firebase/storage.rules',
    '/firebase/firestore.indexes.json',
    '/firebase/set-owner-claim.mjs',
    '/firebase-blueprint.json',
    '/ANDROID_SETUP.md',
  ],
  { query: '?raw', import: 'default', eager: true }
);

function classifyGroup(cleanPath: string): ProjectFileEntry['group'] {
  if (cleanPath.startsWith('firebase/') || cleanPath === 'firebase-blueprint.json' || cleanPath === 'ANDROID_SETUP.md' || cleanPath.endsWith('google-services.json.template')) {
    return 'Firebase & Setup';
  }
  if (cleanPath.endsWith('.gradle.kts') || cleanPath.endsWith('.toml') || cleanPath.endsWith('.properties') || cleanPath.endsWith('.pro') || cleanPath.endsWith('.yml')) {
    return 'Gradle & Build';
  }
  if (cleanPath.endsWith('.xml')) {
    return 'Manifest & Res';
  }
  if (cleanPath.includes('/ui/screens/')) {
    return 'Kotlin Screens';
  }
  if (cleanPath.includes('/ui/viewmodel/')) {
    return 'Kotlin ViewModels';
  }
  return 'Kotlin Core & Data';
}

function detectLanguage(path: string): string {
  if (path.endsWith('.kt') || path.endsWith('.kts')) return 'kotlin';
  if (path.endsWith('.xml')) return 'xml';
  if (path.endsWith('.rules')) return 'rules';
  if (path.endsWith('.json') || path.endsWith('.template')) return 'json';
  if (path.endsWith('.toml')) return 'toml';
  if (path.endsWith('.mjs')) return 'javascript';
  if (path.endsWith('.md')) return 'markdown';
  return 'text';
}

export const ANDROID_PROJECT_FILES: ProjectFileEntry[] = Object.entries(rawModules)
  .map(([rawPath, content]) => {
    const cleanPath = rawPath.replace(/^\//, '');
    const parts = cleanPath.split('/');
    return {
      path: cleanPath,
      name: parts[parts.length - 1],
      group: classifyGroup(cleanPath),
      language: detectLanguage(cleanPath),
      content: typeof content === 'string' ? content : '',
    };
  })
  .sort((a, b) => a.path.localeCompare(b.path));

export function getProjectFileByPath(path: string): ProjectFileEntry | undefined {
  return ANDROID_PROJECT_FILES.find((f) => f.path === path);
}
