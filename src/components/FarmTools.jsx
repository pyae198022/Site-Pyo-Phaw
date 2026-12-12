import React, { useMemo, useState } from 'react';
import {
  CalendarDays,
  Camera,
  Check,
  DollarSign,
  Plus,
  Sprout,
  Trash2,
  CheckCircle2,
  AlertTriangle,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import PageHeader from './PageHeader';

const keyFor = (user) =>
  `site-pyo-phaw-farm-tools:${user?.id || user?.phone || user?.email || 'farmer'}`;

const readStore = (key) => {
  try {
    return JSON.parse(localStorage.getItem(key) || '{"tasks":[],"logs":[],"reports":[]}');
  } catch {
    return { tasks: [], logs: [], reports: [] };
  }
};

const today = () => new Date().toISOString().slice(0, 10);
const money = (value) =>
  Number(value || 0).toLocaleString(undefined, { maximumFractionDigits: 2 });

function FarmToolsBoard({ storeKey }) {
  const { t } = useLanguage();
  const [data, setData] = useState(() => readStore(storeKey));
  const [tab, setTab] = useState('tasks');
  const [notice, setNotice] = useState('');
  const [selectedFileName, setSelectedFileName] = useState('');

  const save = (next) => {
    try {
      localStorage.setItem(storeKey, JSON.stringify(next));
      setData(next);
      setNotice(t.farmTools.savedNotice);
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
    ['tasks', t.farmTools.tabTasks, CalendarDays],
    ['logs', t.farmTools.tabLogs, Sprout],
    ['costs', t.farmTools.tabCosts, DollarSign],
    ['reports', t.farmTools.tabReports, Camera],
  ];

  return (
    <div className="page-shell">
      <PageHeader
        icon={CalendarDays}
        title={t.farmTools.title}
        subtitle={t.farmTools.subtitle}
        gradient="from-[#164b36] to-[#2d7a53]"
      />

      <div className="grid gap-3 sm:grid-cols-3">
        <Summary label={t.farmTools.costsLabel} value={`${money(totals.costs)} ${t.farmTools.mmk}`} />
        <Summary label={t.farmTools.salesLabel} value={`${money(totals.sales)} ${t.farmTools.mmk}`} />
        <Summary
          label={t.farmTools.balanceLabel}
          value={`${money(totals.profit)} ${t.farmTools.mmk}`}
          highlight={totals.profit >= 0 ? 'positive' : 'negative'}
        />
      </div>

      <div className="flex gap-2 overflow-x-auto pb-1" role="tablist" aria-label="Farm tools">
        {tabs.map(([id, label, Icon]) => {
          const selected = tab === id;
          return (
            <button
              key={id}
              type="button"
              role="tab"
              aria-selected={selected}
              onClick={() => {
                setTab(id);
                setNotice('');
              }}
              className={`inline-flex min-h-12 shrink-0 items-center gap-2 rounded-2xl px-4 text-sm font-bold border transition-colors cursor-pointer ${
                selected
                  ? 'bg-[#164b36] text-white border-[#164b36] shadow-sm'
                  : 'bg-white text-gray-800 border-[#cfd5c7] hover:border-forest-500'
              }`}
            >
              <Icon size={17} aria-hidden="true" />
              {label}
            </button>
          );
        })}
      </div>

      {notice && (
        <p
          className="flex items-center gap-2 rounded-2xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-semibold text-emerald-900"
          role="status"
        >
          <CheckCircle2 size={17} className="shrink-0 text-emerald-700" aria-hidden="true" />
          {notice}
        </p>
      )}

      {tab === 'tasks' && (
        <section className="grid gap-5 lg:grid-cols-[0.85fr_1.15fr]">
          <form onSubmit={addTask} className="glass-card space-y-4 p-5 sm:p-6">
            <h2 className="text-lg font-bold text-gray-900">{t.farmTools.addTaskTitle}</h2>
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
            <button type="submit" className="btn-primary w-full inline-flex items-center justify-center gap-2">
              <Plus size={18} aria-hidden="true" />
              {t.farmTools.addReminderBtn}
            </button>
          </form>

          <div className="space-y-3">
            <h2 className="text-lg font-bold text-gray-900">{t.farmTools.tasksListTitle}</h2>
            {data.tasks.length ? (
              <ul className="space-y-3">
                {data.tasks.map((task) => (
                  <li
                    key={task.id}
                    className="flex items-center gap-3.5 rounded-2xl border border-[#e3e6dc] bg-white p-4 shadow-xs"
                  >
                    <button
                      type="button"
                      onClick={() => toggleTask(task.id)}
                      aria-label={task.done ? 'Mark task incomplete' : 'Mark task complete'}
                      className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-full border-2 transition-colors cursor-pointer ${
                        task.done
                          ? 'bg-[#166534] border-[#166534] text-white'
                          : 'border-[#9fb3a5] text-transparent hover:border-forest-600'
                      }`}
                    >
                      <Check size={18} aria-hidden="true" />
                    </button>
                    <div className="min-w-0 flex-1">
                      <p
                        className={`text-base font-bold ${
                          task.done ? 'text-gray-500 line-through' : 'text-gray-900'
                        }`}
                      >
                        {task.title}
                      </p>
                      <p className="text-sm text-gray-600">
                        {task.crop} · {task.date}
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => remove('tasks', task.id)}
                      aria-label="Delete task"
                      className="flex h-11 w-11 items-center justify-center rounded-xl text-gray-500 hover:bg-red-50 hover:text-red-700 cursor-pointer"
                    >
                      <Trash2 size={18} aria-hidden="true" />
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
        <section className="grid gap-5 lg:grid-cols-[0.85fr_1.15fr]">
          <form onSubmit={addLog} className="glass-card space-y-4 p-5 sm:p-6">
            <h2 className="text-lg font-bold text-gray-900">{t.farmTools.addLogTitle}</h2>
            <Field
              label={t.farmTools.cropOrField}
              name="crop"
              required
              placeholder={t.farmTools.cropOrFieldPlaceholder}
            />
            <Field label={t.farmTools.date} name="date" type="date" required defaultValue={today()} />
            <label className="block text-sm font-semibold text-gray-800">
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
            <button type="submit" className="btn-primary w-full inline-flex items-center justify-center gap-2">
              <Plus size={18} aria-hidden="true" />
              {t.farmTools.saveLogBtn}
            </button>
          </form>

          <div className="space-y-3">
            <h2 className="text-lg font-bold text-gray-900">{t.farmTools.logsListTitle}</h2>
            {data.logs.length ? (
              <ul className="space-y-3">
                {data.logs.map((item) => (
                  <li
                    key={item.id}
                    className="rounded-2xl border border-[#e3e6dc] bg-white p-4 shadow-xs"
                  >
                    <div className="flex items-start justify-between gap-3">
                      <div className="min-w-0">
                        <p className="text-base font-bold text-gray-900">
                          {item.crop} ·{' '}
                          {item.type === 'Harvest' ? t.farmTools.typeHarvest : t.farmTools.typeFieldWork}
                        </p>
                        <p className="text-sm text-gray-600">
                          {item.date}
                          {item.quantity ? ` · ${item.quantity} ${item.unit || ''}` : ''}
                        </p>
                        <p className="mt-2 text-sm font-semibold text-gray-800 tabular-nums">
                          {t.farmTools.costMmk}: {money(item.cost)} {t.farmTools.mmk} ·{' '}
                          {t.farmTools.salesMmk}: {money(item.sales)} {t.farmTools.mmk}
                        </p>
                        {item.note && <p className="mt-1 text-sm text-gray-600">{item.note}</p>}
                      </div>
                      <button
                        type="button"
                        onClick={() => remove('logs', item.id)}
                        aria-label="Delete record"
                        className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl text-gray-500 hover:bg-red-50 hover:text-red-700 cursor-pointer"
                      >
                        <Trash2 size={18} aria-hidden="true" />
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
        <section className="glass-card space-y-5 p-5 sm:p-7">
          <h2 className="text-xl font-bold text-gray-900">{t.farmTools.costsTitle}</h2>
          <p className="max-w-3xl text-sm sm:text-base leading-relaxed text-gray-700">
            {t.farmTools.costsBody}
          </p>
          <div className="grid gap-3 sm:grid-cols-3">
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
            className="btn-primary inline-flex items-center justify-center gap-2"
          >
            <Plus size={18} aria-hidden="true" />
            {t.farmTools.addCostBtn}
          </button>
        </section>
      )}

      {tab === 'reports' && (
        <section className="grid gap-5 lg:grid-cols-[0.85fr_1.15fr]">
          <form onSubmit={addReport} className="glass-card space-y-4 p-5 sm:p-6">
            <h2 className="text-lg font-bold text-gray-900">{t.farmTools.reportTitle}</h2>
            <Field
              label={t.farmTools.cropOrField}
              name="crop"
              required
              placeholder={t.farmTools.reportCropPlaceholder}
            />
            <label className="block text-sm font-semibold text-gray-800">
              {t.farmTools.symptomsLabel}
              <textarea
                name="symptoms"
                required
                rows="4"
                className="input-field mt-1.5"
                placeholder={t.farmTools.symptomsPlaceholder}
              />
            </label>
            <label className="block text-sm font-semibold text-gray-800">
              {t.farmTools.severityLabel}
              <select name="severity" className="select-field mt-1.5">
                <option value="Mild">{t.farmTools.severityMild}</option>
                <option value="Moderate">{t.farmTools.severityModerate}</option>
                <option value="Severe">{t.farmTools.severitySevere}</option>
              </select>
            </label>

            <div className="space-y-1.5">
              <span className="block text-sm font-semibold text-gray-800">
                {t.farmTools.photoLabel}
              </span>
              <label className="flex min-h-12 w-full items-center justify-center gap-2 rounded-2xl border-2 border-dashed border-[#bfc9b4] bg-[#fafbf8] px-4 py-3 text-sm font-semibold text-forest-800 hover:border-forest-500 hover:bg-[#eff7f1] transition-colors cursor-pointer">
                <Camera size={18} aria-hidden="true" />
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

            <p className="flex items-start gap-2 rounded-xl bg-amber-50 border border-amber-200 px-3.5 py-2.5 text-xs leading-relaxed text-amber-900">
              <AlertTriangle size={15} className="mt-0.5 shrink-0 text-amber-700" aria-hidden="true" />
              <span>{t.farmTools.reportWarning}</span>
            </p>

            <button type="submit" className="btn-primary w-full inline-flex items-center justify-center gap-2">
              <Camera size={18} aria-hidden="true" />
              {t.farmTools.saveReportBtn}
            </button>
          </form>

          <div className="space-y-3">
            <h2 className="text-lg font-bold text-gray-900">{t.farmTools.reportsListTitle}</h2>
            {data.reports.length ? (
              <ul className="space-y-3">
                {data.reports.map((report) => (
                  <li
                    key={report.id}
                    className="rounded-2xl border border-[#e3e6dc] bg-white p-4 shadow-xs"
                  >
                    <div className="flex items-start justify-between gap-3">
                      <div className="min-w-0">
                        <p className="text-base font-bold text-gray-900">
                          {report.crop} · {report.severity}
                        </p>
                        <p className="text-sm text-gray-600">{report.date}</p>
                        <p className="mt-2 text-sm text-gray-800 leading-relaxed">
                          {report.symptoms}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() => remove('reports', report.id)}
                        aria-label="Delete report"
                        className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl text-gray-500 hover:bg-red-50 hover:text-red-700 cursor-pointer"
                      >
                        <Trash2 size={18} aria-hidden="true" />
                      </button>
                    </div>
                    {report.photo && (
                      <img
                        src={report.photo}
                        alt={`Crop problem reported for ${report.crop}`}
                        className="mt-3 max-h-64 w-full rounded-2xl object-cover"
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

      <p className="text-xs text-gray-600">{t.farmTools.deviceOnlyNote}</p>
    </div>
  );
}

export default function FarmTools() {
  const { user } = useAuth();
  const storeKey = keyFor(user);
  return <FarmToolsBoard key={storeKey} storeKey={storeKey} />;
}

function Field({ label, name, type = 'text', ...props }) {
  return (
    <label className="block text-sm font-semibold text-gray-800">
      {label}
      <input name={name} type={type} className="input-field mt-1.5" {...props} />
    </label>
  );
}

function Summary({ label, value, highlight }) {
  const valColor =
    highlight === 'positive'
      ? 'text-[#166534]'
      : highlight === 'negative'
        ? 'text-[#991b1b]'
        : 'text-gray-900';
  return (
    <div className="rounded-2xl border border-[#e3e6dc] bg-white p-4 sm:p-5 shadow-xs">
      <p className="text-xs sm:text-sm font-semibold text-gray-600">{label}</p>
      <p className={`mt-1 text-xl sm:text-2xl font-bold tabular-nums ${valColor}`}>{value}</p>
    </div>
  );
}

function Empty({ children }) {
  return (
    <p className="rounded-2xl border-2 border-dashed border-[#cfd5c7] bg-white p-6 text-sm text-gray-600">
      {children}
    </p>
  );
}
