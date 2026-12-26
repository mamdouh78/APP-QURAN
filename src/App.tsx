import { useState } from 'react';
import { Code2, Download, Map, Smartphone } from 'lucide-react';
import { AppIcon } from './components/AppIcon';
import { CodeExplorer } from './components/CodeExplorer';
import { Phase1PhoneSimulator } from './components/Phase1PhoneSimulator';
import { RoadmapView } from './components/RoadmapView';
import { isDesktopElectron } from './utils/webAudioBoost';

type StudioTab = 'simulator' | 'code' | 'roadmap';

export default function App() {
  const [activeTab, setActiveTab] = useState<StudioTab>('simulator');
  const isDesktopApp = isDesktopElectron();

  if (isDesktopApp) {
    return (
      <div className="h-screen w-screen bg-slate-950 text-slate-100 overflow-hidden">
        <Phase1PhoneSimulator isDesktopApp />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col">
      <header className="bg-slate-900/95 border-b border-slate-800 sticky top-0 z-40 backdrop-blur">
        <div className="max-w-7xl mx-auto px-4 py-3 flex flex-col md:flex-row items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <AppIcon className="w-10 h-10 rounded-xl shadow-md" />
            <div>
              <div className="flex items-center gap-2">
                <h1 className="font-ruqaa text-2xl leading-tight font-bold text-emerald-400">
                  رفيق القرآن الكريم الشامل
                </h1>
                <span className="text-[11px] bg-emerald-500/15 text-emerald-300 border border-emerald-500/30 px-2.5 py-0.5 rounded-full font-semibold">
                  v2.7.0-beta · نسخة تجريبية
                </span>
              </div>
              <p className="text-xs text-slate-400">
                تطبيق أندرويد متكامل وفق منهج أهل السنة والجماعة والأزهر الشريف
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2 flex-wrap justify-center">
            <div className="flex items-center gap-1 bg-slate-950 p-1 rounded-xl border border-slate-800">
              <button
                type="button"
                onClick={() => setActiveTab('simulator')}
                className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold inline-flex items-center gap-1.5 transition ${
                  activeTab === 'simulator'
                    ? 'bg-emerald-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800'
                }`}
              >
                <Smartphone className="w-3.5 h-3.5" />
                <span>محاكي الهاتف</span>
              </button>
              <button
                type="button"
                onClick={() => setActiveTab('code')}
                className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold inline-flex items-center gap-1.5 transition ${
                  activeTab === 'code'
                    ? 'bg-emerald-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800'
                }`}
              >
                <Code2 className="w-3.5 h-3.5" />
                <span>ملفات Android Studio</span>
              </button>
              <button
                type="button"
                onClick={() => setActiveTab('roadmap')}
                className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold inline-flex items-center gap-1.5 transition ${
                  activeTab === 'roadmap'
                    ? 'bg-emerald-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800'
                }`}
              >
                <Map className="w-3.5 h-3.5" />
                <span>خريطة المشروع</span>
              </button>
            </div>

            <a
              href="/RafiqAlQuran-Complete-Project.zip"
              download="RafiqAlQuran-Complete-Project.zip"
              className="bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold px-4 py-2 rounded-xl inline-flex items-center gap-2 shadow-lg transition"
            >
              <Download className="w-4 h-4" />
              <span>تحميل مشروع Android (.zip)</span>
            </a>
          </div>
        </div>
      </header>

      <main className="flex-1 max-w-7xl w-full mx-auto px-4 py-6">
        {activeTab === 'simulator' && <Phase1PhoneSimulator />}
        {activeTab === 'code' && <CodeExplorer />}
        {activeTab === 'roadmap' && <RoadmapView />}
      </main>
    </div>
  );
}
