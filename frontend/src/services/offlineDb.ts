export interface QueuedInspection {
  idempotencyKey: string;
  projectId: string;
  engineerId: string;
  assetVersionId: string;
  observations: string;
  siteLocation: string;
  clientSignerName: string;
  clientSignatureData: string;
  signedAt: string;
  status: 'QUEUED_OFFLINE' | 'SYNCED';
  lastReceipt?: string;
}

const DB_NAME = 'AsterionNexusJapanPWA';
const DB_VERSION = 1;
const STORE_PACKAGES = 'offline_packages';
const STORE_QUEUE = 'sync_queue';

function openDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_PACKAGES)) {
        db.createObjectStore(STORE_PACKAGES, { keyPath: 'projectId' });
      }
      if (!db.objectStoreNames.contains(STORE_QUEUE)) {
        db.createObjectStore(STORE_QUEUE, { keyPath: 'idempotencyKey' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function saveOfflinePackage(pkg: any): Promise<void> {
  const db = await openDb();
  const tx = db.transaction(STORE_PACKAGES, 'readwrite');
  tx.objectStore(STORE_PACKAGES).put(pkg);
}

export async function getOfflinePackage(projectId: string): Promise<any | null> {
  const db = await openDb();
  return new Promise((resolve) => {
    const req = db.transaction(STORE_PACKAGES, 'readonly').objectStore(STORE_PACKAGES).get(projectId);
    req.onsuccess = () => resolve(req.result ?? null);
    req.onerror = () => resolve(null);
  });
}

export async function enqueueSignedInspection(item: QueuedInspection): Promise<void> {
  const db = await openDb();
  const tx = db.transaction(STORE_QUEUE, 'readwrite');
  tx.objectStore(STORE_QUEUE).put(item);
}

export async function listQueuedInspections(): Promise<QueuedInspection[]> {
  const db = await openDb();
  return new Promise((resolve) => {
    const req = db.transaction(STORE_QUEUE, 'readonly').objectStore(STORE_QUEUE).getAll();
    req.onsuccess = () => resolve(req.result ?? []);
    req.onerror = () => resolve([]);
  });
}
