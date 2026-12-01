import { useState } from 'react';
import { ANDROID_PROJECT_FILES } from './data/androidProjectFiles';
import { CodeExplorer } from './components/CodeExplorer';
import { Phase1PhoneSimulator } from './components/Phase1PhoneSimulator';
import { RoadmapView } from './components/RoadmapView';
import { AppIcon } from './components/AppIcon';
import { Download } from 'lucide-react';
import { buildZipBlob, triggerFileDownload } from './utils/zipExport';

type WorkspaceTab = 'app' | 'code' | 'roadmap';

export default function App() {
  const [activeTab, setActiveTab] = useState<WorkspaceTab>('app');

  const handleDownloadProjectZip = () => {
    const a = document.createElement('a');
    a.href = '/RafiqAlQuran-Complete-Project.zip';
    a.download = 'RafiqAlQuran-Complete-Project.zip';
    document.body.appendChild(a);
    a.click();
    a.remove();
  };

  if (activeTab === 'app') {
    return (
      <Phase1PhoneSimulator
        onOpenCode={() => setActiveTab('code')}
        onOpenRoadmap={() => setActiveTab('roadmap')}
      />
    );
  }

  return (
    <div className="min-h-[100dvh] bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-slate-100 flex flex-col">
      <header className="bg-white dark:bg-slate-900 border-b border-slate-200 dark:border-slate-800 shrink-0">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between gap-4">
          <button
            type="button"
            onClick={() => setActiveTab('app')}
            className="inline-flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-slate-100 whitespace-nowrap shrink-0"
          >
            <AppIcon className="w-7 h-7 rounded-lg" />
            <span>العودة للتطبيق</span>
          </button>

          <nav className="flex items-center gap-4 text-xs sm:text-sm font-medium">
            <button
              type="button"
              onClick={() => setActiveTab('code')}
              className={`whitespace-nowrap shrink-0 pb-0.5 transition-colors ${
                activeTab === 'code'
                  ? 'text-teal-700 dark:text-teal-400 border-b-2 border-teal-700 dark:border-teal-400'
                  : 'text-slate-600 dark:text-slate-400'
              }`}
            >
              كود أندرويد
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('roadmap')}
              className={`whitespace-nowrap shrink-0 pb-0.5 transition-colors ${
                activeTab === 'roadmap'
                  ? 'text-teal-700 dark:text-teal-400 border-b-2 border-teal-700 dark:border-teal-400'
                  : 'text-slate-600 dark:text-slate-400'
              }`}
            >
              خارطة المراحل
            </button>
          </nav>

          <button
            type="button"
            onClick={handleDownloadProjectZip}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-white bg-teal-700 rounded-lg hover:bg-teal-800 transition-colors whitespace-nowrap shrink-0"
          >
            <Download className="w-3.5 h-3.5" />
            <span>ZIP</span>
          </button>
        </div>
      </header>

      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 py-6">
        {activeTab === 'code' && <CodeExplorer />}
        {activeTab === 'roadmap' && <RoadmapView />}
      </main>
    </div>
  );
}

