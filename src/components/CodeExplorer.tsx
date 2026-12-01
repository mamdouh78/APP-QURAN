import { useMemo, useState } from 'react';
import { Check, Copy, Download, FileCode2, FolderOpen, Search } from 'lucide-react';
import { ANDROID_PROJECT_FILES, AndroidProjectFile } from '../data/androidProjectFiles';
import { triggerFileDownload } from '../utils/zipExport';
import { AppIcon } from './AppIcon';

const GROUPS: AndroidProjectFile['group'][] = [
  'إعداد Gradle والمانيفست',
  'طبقة البيانات والصوتيات',
  'واجهات Jetpack Compose',
];

export function CodeExplorer() {
  const [selectedFileId, setSelectedFileId] = useState<string>('mushaf-screen');
  const [searchQuery, setSearchQuery] = useState('');
  const [copied, setCopied] = useState(false);

  const filteredFiles = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return ANDROID_PROJECT_FILES;
    return ANDROID_PROJECT_FILES.filter(
      (file) =>
        file.name.toLowerCase().includes(q) ||
        file.path.toLowerCase().includes(q) ||
        file.summaryAr.includes(searchQuery.trim())
    );
  }, [searchQuery]);

  const activeFile = useMemo(
    () =>
      ANDROID_PROJECT_FILES.find((f) => f.id === selectedFileId) ??
      ANDROID_PROJECT_FILES[0],
    [selectedFileId]
  );

  const codeLines = useMemo(() => activeFile.content.split('\n'), [activeFile.content]);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      setCopied(false);
    }
  };

  const handleDownloadSingle = () => {
    const blob = new Blob([activeFile.content], { type: 'text/plain;charset=utf-8' });
    triggerFileDownload(blob, activeFile.name.split('/').pop() || 'file.kt');
  };

  return (
    <section className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
      {/* شجرة ملفات أندرويد ستوديو */}
      <aside className="lg:col-span-4 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl flex flex-col overflow-hidden">
        <div className="p-4 border-b border-slate-200 dark:border-slate-800">
          <div className="flex items-center justify-between gap-2 mb-3">
            <h2 className="inline-flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-slate-100">
              <AppIcon className="w-6 h-6 rounded-md" />
              <span>ملفات مشروع Android Studio</span>
            </h2>
            <span className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
              {ANDROID_PROJECT_FILES.length} ملفاً
            </span>
          </div>
          <div className="relative">
            <Search className="w-4 h-4 text-slate-400 absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="ابحث باسم الملف أو الوظيفة..."
              className="w-full pr-9 pl-3 py-2 text-sm bg-slate-50 dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-lg text-slate-900 dark:text-slate-100 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-teal-600/30 focus:border-teal-700"
            />
          </div>
        </div>

        <div className="p-3 space-y-5 overflow-y-auto max-h-[680px]">
          {filteredFiles.length === 0 ? (
            <div className="py-10 text-center text-sm text-slate-500 dark:text-slate-400">
              لا توجد ملفات مطابقة لنتيجة البحث.
            </div>
          ) : (
            GROUPS.map((group) => {
              const items = filteredFiles.filter((f) => f.group === group);
              if (items.length === 0) return null;
              return (
                <div key={group}>
                  <div className="flex items-center gap-2 px-2 mb-1.5 text-xs font-medium text-slate-500 dark:text-slate-400">
                    <FolderOpen className="w-3.5 h-3.5 shrink-0" />
                    <span>{group}</span>
                  </div>
                  <div className="space-y-1">
                    {items.map((file) => {
                      const isActive = file.id === activeFile.id;
                      return (
                        <button
                          key={file.id}
                          type="button"
                          onClick={() => setSelectedFileId(file.id)}
                          className={`w-full text-right px-3 py-2 rounded-lg transition-colors flex items-center justify-between gap-2 ${
                            isActive
                              ? 'bg-teal-50 dark:bg-teal-950/50 text-teal-900 dark:text-teal-200 font-medium'
                              : 'text-slate-700 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800/70'
                          }`}
                        >
                          <span className="flex items-center gap-2 min-w-0">
                            <FileCode2 className="w-4 h-4 shrink-0 text-teal-700 dark:text-teal-400" />
                            <span className="truncate font-code text-xs" dir="ltr">
                              {file.name}
                            </span>
                          </span>
                          <span className="text-[11px] text-slate-400 shrink-0 uppercase">
                            {file.language}
                          </span>
                        </button>
                      );
                    })}
                  </div>
                </div>
              );
            })
          )}
        </div>
      </aside>

      {/* عارض الكود */}
      <div className="lg:col-span-8 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl flex flex-col overflow-hidden">
        <div className="p-4 border-b border-slate-200 dark:border-slate-800 flex flex-wrap items-center justify-between gap-4">
          <div className="min-w-0">
            <div className="font-code text-xs text-slate-500 dark:text-slate-400 truncate" dir="ltr">
              {activeFile.path}
            </div>
            <p className="text-sm text-slate-800 dark:text-slate-200 mt-1">
              {activeFile.summaryAr}
            </p>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={handleCopy}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg border border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors whitespace-nowrap shrink-0"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-teal-600" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'تم النسخ' : 'نسخ الكود'}</span>
            </button>
            <button
              type="button"
              onClick={handleDownloadSingle}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg bg-teal-700 text-white hover:bg-teal-800 transition-colors whitespace-nowrap shrink-0"
            >
              <Download className="w-3.5 h-3.5" />
              <span>تحميل الملف</span>
            </button>
          </div>
        </div>

        <div
          dir="ltr"
          className="flex-1 bg-slate-950 text-slate-100 overflow-auto max-h-[660px] font-code text-[12.5px] leading-6"
        >
          <table className="w-full border-collapse">
            <tbody>
              {codeLines.map((line, index) => (
                <tr key={index} className="hover:bg-slate-900/70">
                  <td className="select-none text-right pr-4 pl-3 py-0.5 text-slate-500 border-r border-slate-800/80 w-12 tabular-nums">
                    {index + 1}
                  </td>
                  <td className="pl-4 pr-6 py-0.5 whitespace-pre text-slate-100">
                    {line || ' '}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  );
}
