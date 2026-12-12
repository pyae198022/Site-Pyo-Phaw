import React, { useMemo, useState } from 'react';
import {
  Camera,
  Check,
  Plus,
  Trash2,
  CheckCircle2,
  Share2,
  CalendarPlus,
  ChevronDown,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { CROP_TYPES } from '../services/apiService';
import {
  farmToolsKeyFor,
  readFarmToolsStore,
  writeFarmToolsStore,
} from '../services/farmStore';
import { generateCropCalendarTasks } from '../services/cropCalendar';
import { getCropLabel } from '../i18n/translations';
import PageHeader from './PageHeader';

const today = () => new Date().toISOString().slice(0, 10);
const money = (value) =>
  Number(value || 0).toLocaleString(undefined, { maximumFractionDigits: 2 });

async function dataUrlToFile(dataUrl, filename) {
  const res = await fetch(dataUrl);
  const blob = await res.blob();
  return new File([blob], filename, { type: blob.type || 'image/jpeg' });
}

function FarmToolsBoard({ storeKey }) {
  const { t, lang } = useLanguage();
  const [data, setData] = useState(() => readFarmToolsStore(storeKey));
  const [tab, setTab] = useState('tasks');
  const [notice, setNotice] = useState('');
  const [selectedFileName, setSelectedFileName] = useState('');
  const [showSchedule, setShowSchedule] = useState(false);
  const [scheduleCrop, setScheduleCrop] = useState('Paddy');
  const [scheduleDate, setScheduleDate] = useState(today());

  const save = (next, customNotice) => {
    try {
      writeFarmToolsStore(storeKey, next);
      setData(next);
      setNotice(customNotice || t.farmTools.savedNotice);
    } catch {
      setNotice(t.farmTools.saveError);
    }
  };

  const totals = useMemo(() => {
    const costs = data.logs.reduce((sum, item) => sum + Number(item.cost || 0), 0);
    const sales = data.logs.reduce((sum, item) => sum + Number(item.sales || 0), 0);
    return { costs, sales, profit: sales - costs };
  }, [data.logs]);

  const addTask = (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    save({
      ...data,
      tasks: [
        {
          id: crypto.randomUUID(),
          crop: form.get('crop'),
          title: form.get('title'),
          date: form.get('date'),
          done: false,
        },
        ...data.tasks,
      ],
    });
    event.currentTarget.reset();
  };

  const handleGenerateSchedule = (event) => {
    event.preventDefault();
    const tasks = generateCropCalendarTasks({
      cropName: getCropLabel(scheduleCrop, lang),
      sowingDate: scheduleDate,
      lang,
    });
    save(
      {
        ...data,
        tasks: [...tasks, ...data.tasks],
      },
      t.farmTools.scheduleAdded,
    );
    setShowSchedule(false);
  };

  const addLog = (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    save({
      ...data,
      logs: [
        {
          id: crypto.randomUUID(),
          crop: form.get('crop'),
          date: form.get('date'),
          type: form.get('type'),
          quantity: form.get('quantity'),
          unit: form.get('unit'),
          cost: form.get('cost'),
          sales: form.get('sales'),
          note: form.get('note'),
        },
        ...data.logs,
      ],
    });
    event.currentTarget.reset();
  };

  const addReport = async (event) => {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(event.currentTarget);
    const file = form.get('photo');
    if (file?.size > 2 * 1024 * 1024) {
      setNotice(t.farmTools.photoTooBig);
      return;
    }
    const photo = file?.size
      ? await new Promise((resolve, reject) => {
          const reader = new FileReader();
          reader.onload = () => resolve(reader.result);
          reader.onerror = reject;
          reader.readAsDataURL(file);
        })
      : '';
    save({
      ...data,
      reports: [
        {
          id: crypto.randomUUID(),
          crop: form.get('crop'),
          date: today(),
          symptoms: form.get('symptoms'),
          severity: form.get('severity'),
          photo,
        },
        ...data.reports,
      ],
    });
    formElement.reset();
    setSelectedFileName('');
  };

  const handleShareReport = async (report) => {
    const summaryText = [
      `${t.farmTools.shareHeader}`,
      `${report.crop} (${report.severity})`,
      `${report.date}`,
      `${report.symptoms}`,
    ].join('\n');

    if (typeof navigator !== 'undefined' && navigator.share) {
      try {
        if (report.photo && navigator.canShare) {
          const file = await dataUrlToFile(report.photo, 'crop-problem.jpg');
          if (navigator.canShare({ files: [file] })) {
            await navigator.share({
              title: `${t.farmTools.shareHeader} — ${report.crop}`,
              text: summaryText,
              files: [file],
            });
            return;
          }
        }
        await navigator.share({
          title: `${t.farmTools.shareHeader} — ${report.crop}`,
          text: summaryText,
        });
        return;
      } catch (err) {
        if (err?.name === 'AbortError') return;
      }
    }

    if (typeof navigator !== 'undefined' && navigator.clipboard?.writeText) {
      try {
        await navigator.clipboard.writeText(summaryText);
        setNotice(t.farmTools.reportCopied);
      } catch {
        // Ignore clipboard errors
      }
    }
  };

  const remove = (collection, id) =>
    save({
      ...data,
      [collection]: data[collection].filter((item) => item.id !== id),
    });

  const toggleTask = (id) =>
    save({
      ...data,
      tasks: data.tasks.map((task) => (task.id === id ? { ...task, done: !task.done } : task)),
    });

  const tabs = [
    ['tasks', t.farmTools.tabTasksShort, t.farmTools.tabTasks],
    ['logs', t.farmTools.tabLogsShort, t.farmTools.tabLogs],
    ['costs', t.farmTools.tabCostsShort, t.farmTools.tabCosts],
    ['reports', t.farmTools.tabReportsShort, t.farmTools.tabReports],
  ];

  return (
    <div className="page-shell">
      <PageHeader title={t.farmTools.title} subtitle={t.farmTools.subtitle} />

      <div className="surface-card grid divide-y divide-[#ece9df] sm:divide-y-0 sm:divide-x sm:grid-cols-3">
        <Summary label={t.farmTools.costsLabel} value={`${money(totals.costs)} ${t.farmTools.mmk}`} />
        <Summary label={t.farmTools.salesLabel} value={`${money(totals.sales)} ${t.farmTools.mmk}`} />
        <Summary
          label={t.farmTools.balanceLabel}
          value={`${money(totals.profit)} ${t.farmTools.mmk}`}
          highlight={totals.profit >= 0 ? 'positive' : 'negative'}
        />
      </div>

      <div className="grid grid-cols-2 gap-2" role="tablist" aria-label="Farm tools">
        {tabs.map(([id, shortLabel, fullLabel]) => {
          const selected = tab === id;
          return (
            <button
              key={id}
              type="button"
              role="tab"
              aria-selected={selected}
              aria-label={fullLabel}
              onClick={() => {
                setTab(id);
                setNotice('');
              }}
              className={`min-h-16 rounded-2xl border px-3 py-2 text-center transition-colors cursor-pointer ${
                selected
                  ? 'border-[#1b4d38] bg-[#1b4d38] text-white'
                  : 'border-[#e4e1d8] bg-white text-[#17231b] hover:bg-[#f7f6f2]'
              }`}
            >
              <span className="block text-base font-bold leading-snug">{shortLabel}</span>
              <span className={`mt-0.5 block text-xs leading-snug ${selected ? 'text-white/80' : 'text-[#515e54]'}`}>
                {fullLabel}
              </span>
            </button>
          );
        })}
      </div>

      {notice && (
        <p
          className="flex items-center gap-2 rounded-xl border border-[#cde2d2] bg-[#eff7f1] px-4 py-3 text-sm font-semibold text-[#184c32]"
          role="status"
        >
          <CheckCircle2 size={16} className="shrink-0" aria-hidden="true" />
          {notice}
        </p>
      )}

      {tab === 'tasks' && (
        <section className="grid gap-6 lg:grid-cols-[0.85fr_1.15fr]">
          <div className="space-y-4">
            <form onSubmit={addTask} className="surface-card space-y-4 p-5 sm:p-6">
              <div className="flex items-center justify-between gap-2">
                <h2 className="text-base font-bold text-[#17231b]">{t.farmTools.addTaskTitle}</h2>
                <button
                  type="button"
                  onClick={() => setShowSchedule((p) => !p)}
                  aria-expanded={showSchedule}
                  className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#1b4d38] hover:underline cursor-pointer"
                >
                  <CalendarPlus size={14} aria-hidden="true" />
                  {t.farmTools.generateScheduleBtn}
                </button>
              </div>
              <Field
                label={t.farmTools.cropOrField}
                name="crop"
                required
                placeholder={t.farmTools.cropOrFieldPlaceholder}
              />
              <Field
                label={t.farmTools.taskTitle}
                name="title"
                required
                placeholder={t.farmTools.taskPlaceholder}
              />
              <Field label={t.farmTools.dueDate} name="date" type="date" required min={today()} />
              <button type="submit" className="btn-primary w-full">
                <Plus size={17} aria-hidden="true" />
                {t.farmTools.addReminderBtn}
              </button>
            </form>

            {showSchedule && (
              <form
                onSubmit={handleGenerateSchedule}
                className="surface-card space-y-4 p-5 sm:p-6 border-[#1b4d38]/30"
              >
                <h3 className="text-sm font-bold text-[#17231b]">
                  {t.farmTools.generateScheduleBtn}
                </h3>
                <div className="space-y-1.5">
                  <label htmlFor="sched-crop" className="block text-sm font-semibold text-[#17231b]">
                    {t.farmTools.cropLabel}
                  </label>
                  <div className="relative">
                    <select
                      id="sched-crop"
                      value={scheduleCrop}
                      onChange={(e) => setScheduleCrop(e.target.value)}
                      className="select-field"
                    >
                      {CROP_TYPES.map((c) => (
                        <option key={c} value={c}>
                          {getCropLabel(c, lang)}
                        </option>
                      ))}
                    </select>
                    <ChevronDown
                      size={17}
                      className="pointer-events-none absolute right-3.5 top-1/2 -translate-y-1/2 text-[#657268]"
                      aria-hidden="true"
                    />
                  </div>
                </div>
                <label className="block text-sm font-semibold text-[#17231b]">
                  {t.farmTools.sowingDateLabel}
                  <input
                    type="date"
                    required
                    value={scheduleDate}
                    onChange={(e) => setScheduleDate(e.target.value)}
                    className="input-field mt-1.5"
                  />
                </label>
                <button type="submit" className="btn-secondary w-full">
                  <CalendarPlus size={16} aria-hidden="true" />
                  {t.farmTools.createScheduleBtn}
                </button>
              </form>
            )}
          </div>

          <div className="space-y-3">
            <h2 className="text-base font-bold text-[#17231b]">{t.farmTools.tasksListTitle}</h2>
            {data.tasks.length ? (
              <ul className="surface-card divide-y divide-[#ece9df]">
                {data.tasks.map((task) => (
                  <li key={task.id} className="flex items-center gap-3.5 p-4">
                    <button
                      type="button"
                      onClick={() => toggleTask(task.id)}
                      aria-label={task.done ? 'Mark task incomplete' : 'Mark task complete'}
                      className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full border-2 transition-colors cursor-pointer ${
                        task.done
                          ? 'bg-[#1b4d38] border-[#1b4d38] text-white'
                          : 'border-[#b7bfb5] text-transparent hover:border-[#1b4d38]'
                      }`}
                    >
                      <Check size={16} aria-hidden="true" />
                    </button>
                    <div className="min-w-0 flex-1">
                      <p
                        className={`text-sm sm:text-base font-semibold ${
                          task.done ? 'text-[#657268] line-through' : 'text-[#17231b]'
                        }`}
                      >
                        {task.title}
                      </p>
                      <p className="text-xs sm:text-sm text-[#515e54]">
                        {task.crop} · {task.date}
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => remove('tasks', task.id)}
                      aria-label="Delete task"
                      className="flex h-10 w-10 items-center justify-center rounded-xl text-[#657268] hover:bg-[#fef4f4] hover:text-[#8d1c1c] cursor-pointer"
                    >
                      <Trash2 size={17} aria-hidden="true" />
                    </button>
                  </li>
                ))}
              </ul>
            ) : (
              <Empty>{t.farmTools.tasksEmpty}</Empty>
            )}
          </div>
        </section>
      )}

      {tab === 'logs' && (
        <section className="grid gap-6 lg:grid-cols-[0.85fr_1.15fr]">
          <form onSubmit={addLog} className="surface-card space-y-4 p-5 sm:p-6 h-fit">
            <h2 className="text-base font-bold text-[#17231b]">{t.farmTools.addLogTitle}</h2>
            <Field
              label={t.farmTools.cropOrField}
              name="crop"
              required
              placeholder={t.farmTools.cropOrFieldPlaceholder}
            />
            <Field label={t.farmTools.date} name="date" type="date" required defaultValue={today()} />
            <label className="block text-sm font-semibold text-[#17231b]">
              {t.farmTools.recordType}
              <select name="type" className="select-field mt-1.5">
                <option value="Field work">{t.farmTools.typeFieldWork}</option>
                <option value="Harvest">{t.farmTools.typeHarvest}</option>
              </select>
            </label>
            <div className="grid grid-cols-2 gap-3">
              <Field
                label={t.farmTools.quantity}
                name="quantity"
                type="number"
                inputMode="decimal"
                min="0"
                step="any"
                placeholder="0"
              />
              <Field
                label={t.farmTools.unit}
                name="unit"
                placeholder={t.farmTools.unitPlaceholder}
              />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <Field
                label={t.farmTools.costMmk}
                name="cost"
                type="number"
                inputMode="decimal"
                min="0"
                step="any"
                placeholder="0"
              />
              <Field
                label={t.farmTools.salesMmk}
                name="sales"
                type="number"
                inputMode="decimal"
                min="0"
                step="any"
                placeholder="0"
              />
            </div>
            <Field
              label={t.farmTools.notesOpt}
              name="note"
              placeholder={t.farmTools.notesPlaceholder}
            />
            <button type="submit" className="btn-primary w-full">
              <Plus size={17} aria-hidden="true" />
              {t.farmTools.saveLogBtn}
            </button>
          </form>

          <div className="space-y-3">
            <h2 className="text-base font-bold text-[#17231b]">{t.farmTools.logsListTitle}</h2>
            {data.logs.length ? (
              <ul className="surface-card divide-y divide-[#ece9df]">
                {data.logs.map((item) => (
                  <li key={item.id} className="p-4">
                    <div className="flex items-start justify-between gap-3">
                      <div className="min-w-0">
                        <p className="text-sm sm:text-base font-bold text-[#17231b]">
                          {item.crop} ·{' '}
                          {item.type === 'Harvest' ? t.farmTools.typeHarvest : t.farmTools.typeFieldWork}
                        </p>
                        <p className="text-xs sm:text-sm text-[#515e54]">
                          {item.date}
                          {item.quantity ? ` · ${item.quantity} ${item.unit || ''}` : ''}
                        </p>
                        <p className="mt-1.5 text-sm font-semibold text-[#17231b] tabular-nums">
                          {t.farmTools.costMmk}: {money(item.cost)} {t.farmTools.mmk} ·{' '}
                          {t.farmTools.salesMmk}: {money(item.sales)} {t.farmTools.mmk}
                        </p>
                        {item.note && <p className="mt-1 text-sm text-[#515e54]">{item.note}</p>}
                      </div>
                      <button
                        type="button"
                        onClick={() => remove('logs', item.id)}
                        aria-label="Delete record"
                        className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-[#657268] hover:bg-[#fef4f4] hover:text-[#8d1c1c] cursor-pointer"
                      >
                        <Trash2 size={17} aria-hidden="true" />
                      </button>
                    </div>
                  </li>
                ))}
              </ul>
            ) : (
              <Empty>{t.farmTools.logsEmpty}</Empty>
            )}
          </div>
        </section>
      )}

      {tab === 'costs' && (
        <section className="surface-card space-y-5 p-5 sm:p-7">
          <h2 className="text-lg font-bold text-[#17231b]">{t.farmTools.costsTitle}</h2>
          <div className="grid gap-3 sm:grid-cols-3 rounded-xl bg-[#f7f6f2] border border-[#e4e1d8] divide-y sm:divide-y-0 sm:divide-x divide-[#e4e1d8]">
            <Summary label={t.farmTools.costsLabel} value={`${money(totals.costs)} ${t.farmTools.mmk}`} />
            <Summary label={t.farmTools.salesLabel} value={`${money(totals.sales)} ${t.farmTools.mmk}`} />
            <Summary
              label={t.farmTools.balanceLabel}
              value={`${money(totals.profit)} ${t.farmTools.mmk}`}
              highlight={totals.profit >= 0 ? 'positive' : 'negative'}
            />
          </div>
          <button
            type="button"
            onClick={() => setTab('logs')}
            className="btn-primary"
          >
            <Plus size={17} aria-hidden="true" />
            {t.farmTools.addCostBtn}
          </button>
        </section>
      )}

      {tab === 'reports' && (
        <section className="grid gap-6 lg:grid-cols-[0.85fr_1.15fr]">
          <form onSubmit={addReport} className="surface-card space-y-4 p-5 sm:p-6 h-fit">
            <h2 className="text-base font-bold text-[#17231b]">{t.farmTools.reportTitle}</h2>
            <Field
              label={t.farmTools.cropOrField}
              name="crop"
              required
              placeholder={t.farmTools.reportCropPlaceholder}
            />
            <label className="block text-sm font-semibold text-[#17231b]">
              {t.farmTools.symptomsLabel}
              <textarea
                name="symptoms"
                required
                rows="4"
                className="input-field mt-1.5"
                placeholder={t.farmTools.symptomsPlaceholder}
              />
            </label>
            <label className="block text-sm font-semibold text-[#17231b]">
              {t.farmTools.severityLabel}
              <select name="severity" className="select-field mt-1.5">
                <option value="Mild">{t.farmTools.severityMild}</option>
                <option value="Moderate">{t.farmTools.severityModerate}</option>
                <option value="Severe">{t.farmTools.severitySevere}</option>
              </select>
            </label>

            <div className="space-y-1.5">
              <span className="block text-sm font-semibold text-[#17231b]">
                {t.farmTools.photoLabel}
              </span>
              <label className="flex min-h-12 w-full items-center justify-center gap-2 rounded-xl border border-[#cfcbb9] bg-[#f7f6f2] px-4 py-2.5 text-sm font-semibold text-[#17231b] hover:bg-[#ece9df] transition-colors cursor-pointer">
                <Camera size={17} aria-hidden="true" />
                <span className="truncate">
                  {selectedFileName || t.farmTools.choosePhotoBtn}
                </span>
                <input
                  name="photo"
                  type="file"
                  accept="image/*"
                  capture="environment"
                  className="visually-hidden"
                  onChange={(e) => setSelectedFileName(e.target.files?.[0]?.name || '')}
                />
              </label>
            </div>

            <button type="submit" className="btn-primary w-full">
              <Camera size={17} aria-hidden="true" />
              {t.farmTools.saveReportBtn}
            </button>
          </form>

          <div className="space-y-3">
            <h2 className="text-base font-bold text-[#17231b]">{t.farmTools.reportsListTitle}</h2>
            {data.reports.length ? (
              <ul className="surface-card divide-y divide-[#ece9df]">
                {data.reports.map((report) => (
                  <li key={report.id} className="p-4">
                    <div className="flex items-start justify-between gap-3">
                      <div className="min-w-0">
                        <p className="text-sm sm:text-base font-bold text-[#17231b]">
                          {report.crop} · {report.severity}
                        </p>
                        <p className="text-xs sm:text-sm text-[#515e54]">{report.date}</p>
                        <p className="mt-2 text-sm text-[#17231b] leading-relaxed">
                          {report.symptoms}
                        </p>
                      </div>
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => handleShareReport(report)}
                          className="btn-secondary min-h-9 px-2.5 py-1.5 text-xs"
                          aria-label={`${t.farmTools.shareReport} ${report.crop}`}
                        >
                          <Share2 size={14} aria-hidden="true" />
                          <span>{t.farmTools.shareReport}</span>
                        </button>
                        <button
                          type="button"
                          onClick={() => remove('reports', report.id)}
                          aria-label="Delete report"
                          className="flex h-9 w-9 items-center justify-center rounded-xl text-[#657268] hover:bg-[#fef4f4] hover:text-[#8d1c1c] cursor-pointer"
                        >
                          <Trash2 size={16} aria-hidden="true" />
                        </button>
                      </div>
                    </div>
                    {report.photo && (
                      <img
                        src={report.photo}
                        alt={`Crop problem reported for ${report.crop}`}
                        className="mt-3 max-h-64 w-full rounded-xl object-cover"
                      />
                    )}
                  </li>
                ))}
              </ul>
            ) : (
              <Empty>{t.farmTools.reportsEmpty}</Empty>
            )}
          </div>
        </section>
      )}
    </div>
  );
}

export default function FarmTools() {
  const { user } = useAuth();
  const storeKey = farmToolsKeyFor(user);
  return <FarmToolsBoard key={storeKey} storeKey={storeKey} />;
}

function Field({ label, name, type = 'text', ...props }) {
  return (
    <label className="block text-base font-semibold text-[#17231b]">
      {label}
      <input name={name} type={type} className="input-field mt-1.5" {...props} />
    </label>
  );
}

function Summary({ label, value, highlight }) {
  const valColor =
    highlight === 'positive'
      ? 'text-[#1b4d38]'
      : highlight === 'negative'
        ? 'text-[#8d1c1c]'
        : 'text-[#17231b]';
  return (
    <div className="p-4 sm:p-5">
      <p className="text-sm font-medium text-[#515e54] leading-snug">{label}</p>
      <p className={`mt-1 text-xl sm:text-2xl font-bold tabular-nums ${valColor}`}>{value}</p>
    </div>
  );
}

function Empty({ children }) {
  return (
    <div className="surface-card p-6 text-sm text-[#515e54]">
      {children}
    </div>
  );
}
