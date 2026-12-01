import { CheckCircle2, Clock } from 'lucide-react';
import { PROJECT_PHASES } from '../data/roadmapData';
import { AppIcon } from './AppIcon';

export function RoadmapView() {
  return (
    <section className="space-y-6">
      <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl p-6 flex items-start gap-4">
        <AppIcon className="w-12 h-12 rounded-2xl mt-0.5" />
        <div>
          <h2 className="text-xl font-bold text-slate-900 dark:text-slate-100">
            خطة بناء تطبيق «رفيق القرآن» الأصلي (Kotlin + Jetpack Compose)
          </h2>
          <p className="text-sm text-slate-600 dark:text-slate-400 mt-1.5 max-w-3xl">
            تم تقسيم المشروع إلى 5 مراحل هندسية مستقرة تعمل بالواجهات الأصلية لنظام أندرويد (Media3، DataStore، SpeechRecognizer، AlarmManager، وSensorManager). المرحلة الأولى جاهزة ومكتملة بالكود الكامل وقابلة للفتح مباشرة في Android Studio.
          </p>
        </div>
      </div>

      <div className="space-y-4">
        {PROJECT_PHASES.map((phase) => {
          const isComplete = phase.status === 'مكتملة بالكود';
          return (
            <div
              key={phase.phaseNumber}
              className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl p-6"
            >
              <div className="flex flex-wrap items-center justify-between gap-3">
                <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
                  {phase.title}
                </h3>
                <span
                  className={`inline-flex items-center gap-1.5 text-xs font-medium ${
                    isComplete
                      ? 'text-teal-700 dark:text-teal-400'
                      : 'text-slate-500 dark:text-slate-400'
                  }`}
                >
                  {isComplete ? (
                    <CheckCircle2 className="w-4 h-4 shrink-0" />
                  ) : (
                    <Clock className="w-4 h-4 shrink-0" />
                  )}
                  <span>{phase.status}</span>
                </span>
              </div>

              <p className="text-sm text-slate-600 dark:text-slate-400 mt-2 leading-relaxed">
                {phase.scopeSummary}
              </p>

              <div className="mt-4 pt-4 border-t border-slate-100 dark:border-slate-800 grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <div className="text-xs font-medium text-slate-500 dark:text-slate-400 mb-2">
                    المخرجات الأساسية
                  </div>
                  <ul className="space-y-1.5 text-sm text-slate-700 dark:text-slate-300">
                    {phase.deliverables.map((item) => (
                      <li key={item}>• {item}</li>
                    ))}
                  </ul>
                </div>
                <div>
                  <div className="text-xs font-medium text-slate-500 dark:text-slate-400 mb-2">
                    واجهات أندرويد الأصلية المعتمدة
                  </div>
                  <div className="text-xs font-code text-slate-700 dark:text-slate-300 space-y-1" dir="ltr">
                    {phase.androidApis.map((api) => (
                      <div key={api}>{api}</div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
}
