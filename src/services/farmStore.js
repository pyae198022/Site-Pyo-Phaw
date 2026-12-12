export const ACTIVE_FARM_STORAGE_KEY = 'site-pyo-phaw-active-farm';

export function farmToolsKeyFor(user) {
  return `site-pyo-phaw-farm-tools:${user?.id || user?.phone || user?.email || 'farmer'}`;
}

export function readFarmToolsStore(key) {
  try {
    return JSON.parse(localStorage.getItem(key) || '{"tasks":[],"logs":[],"reports":[]}');
  } catch {
    return { tasks: [], logs: [], reports: [] };
  }
}

export function writeFarmToolsStore(key, next) {
  localStorage.setItem(key, JSON.stringify(next));
}

export function appendFarmTasks(user, newTasks) {
  if (!Array.isArray(newTasks) || newTasks.length === 0) return;
  const key = farmToolsKeyFor(user);
  const current = readFarmToolsStore(key);
  const existingTasks = Array.isArray(current.tasks) ? current.tasks : [];
  writeFarmToolsStore(key, {
    ...current,
    tasks: [...newTasks, ...existingTasks],
  });
}

export function getActiveFarmId() {
  try {
    return localStorage.getItem(ACTIVE_FARM_STORAGE_KEY) || '';
  } catch {
    return '';
  }
}

export function setActiveFarmId(farmId) {
  try {
    if (farmId) {
      localStorage.setItem(ACTIVE_FARM_STORAGE_KEY, farmId);
    } else {
      localStorage.removeItem(ACTIVE_FARM_STORAGE_KEY);
    }
  } catch {
    // Ignore storage write errors
  }
}

export function pickActiveFarm(farms) {
  if (!Array.isArray(farms) || farms.length === 0) return null;
  const savedId = getActiveFarmId();
  return farms.find((f) => f.id === savedId) || farms[0];
}
