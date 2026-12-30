import React, { useEffect, useState } from 'react';
import {
  BookOpen, CalendarClock, ClipboardCheck, ShieldCheck, BarChart3,
  Wifi, WifiOff, RefreshCw, AlertTriangle, CheckCircle2, Lock, FileText, Globe
} from 'lucide-react';
import { apiRequest } from './services/api';
import {
  enqueueSignedInspection, getOfflinePackage, listQueuedInspections,
  QueuedInspection, saveOfflinePackage
} from './services/offlineDb';
import { SignaturePad } from './components/SignaturePad';

const ACTORS = [
  { id: '11111111-1111-1111-1111-111111111101', name: 'Haruka Sato', role: 'KNOWLEDGE_STEWARD', label: 'Knowledge Steward (Tokyo)' },
  { id: '11111111-1111-1111-1111-111111111102', name: 'Kenji Takahashi', role: 'REGIONAL_LEAD', label: 'Regional Lead (JP-East)' },
  { id: '11111111-1111-1111-1111-111111111103', name: 'Yuki Watanabe', role: 'PROJECT_MANAGER', label: 'Project Manager (Osaka)' },
  { id: '11111111-1111-1111-1111-111111111104', name: 'Daiki Nakamura', role: 'FIELD_ENGINEER', label: 'Field Engineer (Yokohama)' },
  { id: '11111111-1111-1111-1111-111111111105', name: 'Ren Kobayashi', role: 'PARTNER_ENGINEER', label: 'Partner Engineer (Kansai NDT)' },
  { id: '11111111-1111-1111-1111-111111111106', name: 'Aoi Yamamoto', role: 'SECURITY_OFFICER', label: 'Security Officer (SecOps)' },
  { id: '11111111-1111-1111-1111-111111111107', name: 'Hiroshi Tanaka', role: 'DIRECTOR', label: 'Director (Global / JP)' },
];

type TabKey = 'knowledge' | 'allocation' | 'inspection' | 'identity' | 'analytics';

export default function App() {
  const [activeTab, setActiveTab] = useState<TabKey>('knowledge');
  const [actor, setActor] = useState(ACTORS[0]);
  const [simulatedOffline, setSimulatedOffline] = useState(false);
  const [banner, setBanner] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  // Domain state loaded via REST API
  const [assets, setAssets] = useState<any[]>([]);
  const [specialists, setSpecialists] = useState<any[]>([]);
  const [bookings, setBookings] = useState<any[]>([]);
  const [gatewayLog, setGatewayLog] = useState<any[]>([]);
  const [inspections, setInspections] = useState<any[]>([]);
  const [identities, setIdentities] = useState<any[]>([]);
  const [workspaces, setWorkspaces] = useState<any[]>([]);
  const [outageActive, setOutageActive] = useState(false);
  const [metricsData, setMetricsData] = useState<any>(null);
  const [evidenceBundle, setEvidenceBundle] = useState<any>(null);

  // Offline PWA Inspection State (UC-04, UC-05)
  const [offlinePkg, setOfflinePkg] = useState<any>(null);
  const [syncQueue, setSyncQueue] = useState<QueuedInspection[]>([]);
  const [siteLocation, setSiteLocation] = useState('Shinagawa Viaduct Pier 22, Tokyo');
  const [observations, setObservations] = useState('Anchor bolt torque verified at 420 Nm; ultrasonic phased-array weld scan passed JIS-Z-3060.');
  const [clientSignerName, setClientSignerName] = useState('T. Mori (East Japan Rail Rep)');
  const [sigData, setSigData] = useState('');

  // Allocation form state (UC-03)
  const [allocProjId, setAllocProjId] = useState('33333333-3333-3333-3333-333333333301');
  const [allocSpecId, setAllocSpecId] = useState('77777777-7777-7777-7777-777777777701');
  const [allocCert, setAllocCert] = useState('JIS-NDT-L3');
  const [allocDaysAhead, setAllocDaysAhead] = useState(4);

  const notify = (type: 'ok' | 'err', text: string) => setBanner({ type, text });

  const refreshAll = async () => {
    try {
      const [a, sp, bk, gw, ins, ids, ws, out, met] = await Promise.all([
        apiRequest('/api/knowledge/assets'),
        apiRequest('/api/allocations/specialists'),
        apiRequest('/api/allocations/bookings'),
        apiRequest('/api/allocations/gateway-log'),
        apiRequest('/api/inspections/all'),
        apiRequest('/api/auth-audit/identities'),
        apiRequest(`/api/auth-audit/workspaces?viewerId=${actor.id}`),
        apiRequest('/api/auth-audit/feeds/outage'),
        apiRequest('/api/metrics/governance?region=ALL&minK=5'),
      ]);
      setAssets(a);
      setSpecialists(sp);
      setBookings(bk);
      setGatewayLog(gw);
      setInspections(ins);
      setIdentities(ids);
      setWorkspaces(ws);
      setOutageActive(Boolean(out.outageActive));
      setMetricsData(met);
      setSyncQueue(await listQueuedInspections());
    } catch (e: any) {
      notify('err', `Backend connectivity notice: ${e.message}`);
    }
  };

  useEffect(() => { refreshAll(); }, [actor.id]);

  // UC-07: Peer Review (Demonstrates Separation of Duties BR-02)
  const handleReview = async (versionId: string, contentHash: string) => {
    try {
      await apiRequest('/api/knowledge/reviews', {
        method: 'POST',
        body: JSON.stringify({
          versionId,
          reviewerId: actor.id,
          targetHash: contentHash,
          outcome: 'APPROVED',
          comments: `Independent review signed by ${actor.name} (${actor.role})`
        })
      });
      notify('ok', `UC-07 Approved: Independent review bound to SHA-256 hash ${contentHash.slice(0, 12)}...`);
      refreshAll();
    } catch (e: any) {
      notify('err', `[${e.ruleCode || 'BR-02'}] ${e.message}`);
    }
  };

  // UC-01: Publish Immutable AssetVersion (BR-01)
  const handlePublish = async (versionId: string) => {
    try {
      await apiRequest(`/api/knowledge/versions/${versionId}/publish`, { method: 'POST' });
      notify('ok', 'UC-01 Published: AssetVersion locked as immutable with UTC timestamp (BR-01).');
      refreshAll();
    } catch (e: any) {
      notify('err', `[${e.ruleCode || 'BR-01'}] ${e.message}`);
    }
  };

  // UC-02: Non-Destructive Partner IP Withdrawal (BR-03)
  const handleWithdrawIp = async (sectionId: string, ipOwnerId: string) => {
    try {
      await apiRequest(`/api/knowledge/sections/${sectionId}/withdraw`, {
        method: 'POST',
        body: JSON.stringify({ requesterOrgId: ipOwnerId, reason: 'Partner IP license expired for future reuse' })
      });
      notify('ok', 'UC-02 Withdrawn: SectionBlock marked WITHDRAWN; future reuse blocked while sealed records remain intact (BR-03).');
      refreshAll();
    } catch (e: any) {
      notify('err', `[${e.ruleCode || 'BR-03'}] ${e.message}`);
    }
  };

  // UC-03: Request Specialist Allocation (BR-04, BR-05)
  const handleAllocate = async () => {
    const start = new Date(Date.now() + allocDaysAhead * 86400_000);
    const end = new Date(start.getTime() + 4 * 3600_000);
    try {
      await apiRequest('/api/allocations/bookings', {
        method: 'POST',
        body: JSON.stringify({
          projectId: allocProjId,
          specialistId: allocSpecId,
          slotStart: start.toISOString(),
          slotEnd: end.toISOString(),
          requiredCertCodes: [allocCert]
        })
      });
      notify('ok', 'UC-03 Confirmed (201 Created): Atomic UTC slot locked & Japan site permit issued.');
      refreshAll();
    } catch (e: any) {
      notify('err', `[HTTP ${e.status} | ${e.ruleCode}] ${e.message}`);
    }
  };

  // UC-03 Ext E1: Substitute Specialist -> Cascading Revocation (BR-06)
  const handleSubstitute = async (bookingId: string) => {
    const replacement = '77777777-7777-7777-7777-777777777703'; // Kenji Takahashi
    try {
      const res = await apiRequest(`/api/allocations/bookings/${bookingId}/substitute`, {
        method: 'PUT',
        body: JSON.stringify({ newSpecialistId: replacement })
      });
      notify('ok', `UC-03 Substitution Complete (BR-06): Prior ClientApproval revoked & Access/Travel GW permit ${res.revocationReceipt.sitePermitCode} logged.`);
      refreshAll();
    } catch (e: any) {
      notify('err', `[${e.ruleCode || 'BR-06'}] ${e.message}`);
    }
  };

  // UC-04: Download Offline Package to IndexedDB
  const handleDownloadOfflinePkg = async () => {
    try {
      const pkg = await apiRequest(`/api/inspections/offline-package/${allocProjId}?engineerId=${actor.id}`);
      await saveOfflinePackage(pkg);
      setOfflinePkg(pkg);
      notify('ok', 'UC-04 OfflinePackage cached in browser IndexedDB. You may now toggle Offline Mode.');
    } catch (e: any) {
      notify('err', `[${e.ruleCode || 'UC-09'}] ${e.message}`);
    }
  };

  // UC-04: Seal Client-Signed Draft Locally in IndexedDB with UUIDv4 idempotencyKey
  const handleSealLocalDraft = async () => {
    const pkg = offlinePkg || (await getOfflinePackage(allocProjId));
    const versionId = pkg?.pinnedAssetVersion?.versionId || '66666666-6666-6666-6666-666666666601';
    const item: QueuedInspection = {
      idempotencyKey: crypto.randomUUID(),
      projectId: allocProjId,
      engineerId: actor.id,
      assetVersionId: versionId,
      observations,
      siteLocation,
      clientSignerName,
      clientSignatureData: sigData || 'signed-on-device',
      signedAt: new Date().toISOString(),
      status: 'QUEUED_OFFLINE',
    };
    await enqueueSignedInspection(item);
    setSyncQueue(await listQueuedInspections());
    notify('ok', `UC-04 Sealed locally in IndexedDB (UUIDv4 key: ${item.idempotencyKey.slice(0, 8)}...).`);
  };

  // UC-05: Synchronise Queued Inspection (and Test Idempotent Retry BR-09)
  const handleSyncItem = async (item: QueuedInspection) => {
    if (simulatedOffline) {
      notify('err', 'Device is currently in Offline Mode. Turn Offline Mode OFF to sync queued inspection.');
      return;
    }
    try {
      const receipt = await apiRequest('/api/inspections/sync', {
        method: 'POST',
        body: JSON.stringify(item)
      });
      const updated: QueuedInspection = { ...item, status: 'SYNCED', lastReceipt: receipt.message };
      await enqueueSignedInspection(updated);
      setSyncQueue(await listQueuedInspections());
      notify('ok', `UC-05 Sync Result: ${receipt.message}`);
      refreshAll();
    } catch (e: any) {
      notify('err', `Sync failed: ${e.message}`);
    }
  };

  // UC-10: Retrieve Immutable EvidenceBundle
  const handleLoadEvidence = async (inspectionId: string) => {
    try {
      const bundle = await apiRequest(`/api/auth-audit/evidence/${inspectionId}?requesterId=${actor.id}`);
      setEvidenceBundle(bundle);
      notify('ok', `UC-10 EvidenceBundle assembled | SHA-256 Tamper Check: ${bundle.hashIntegrityVerified ? 'VERIFIED' : 'ALERT'}`);
    } catch (e: any) {
      notify('err', `[UC-10] ${e.message}`);
    }
  };

  // UC-09 Tier-4 Corporate Feed & Outage Simulator
  const toggleFeed = async (identityId: string, source: string, activeFlag: boolean) => {
    await apiRequest('/api/auth-audit/feeds/simulate', {
      method: 'POST',
      body: JSON.stringify({ identityId, source, activeFlag })
    });
    notify('ok', `Tier-4 Simulator: ${source} feed updated to ${activeFlag ? 'ACTIVE' : 'REVOKED/INACTIVE'} (BR-10).`);
    refreshAll();
  };

  const toggleOutage = async () => {
    const next = !outageActive;
    await apiRequest('/api/auth-audit/feeds/outage', {
      method: 'POST',
      body: JSON.stringify({ outageActive: next })
    });
    setOutageActive(next);
    notify('ok', next
      ? 'BR-11 Outage Mode ON: Standard workspaces use 24h TTL cache; RESTRICTED workspaces fail closed.'
      : 'External Corporate Feeds Restored Online.');
    refreshAll();
  };

  return (
    <div className="min-h-screen flex flex-col">
      {/* Top Japan Operations Header + 7-Actor Role Switcher */}
      <header className="bg-indigoJp text-white shadow-md">
        <div className="max-w-7xl mx-auto px-4 py-3 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-full bg-white flex items-center justify-center shadow-inner">
              <span className="w-4 h-4 rounded-full bg-crimsonJp block" />
            </div>
            <div>
              <h1 className="text-lg font-bold tracking-tight flex items-center gap-2">
                Asterion Nexus <span className="text-xs font-semibold px-2 py-0.5 rounded bg-crimsonJp/90">JAPAN OPERATIONS • 日本</span>
              </h1>
              <p className="text-xs text-slate-300">CP70055E Mobile Web Component PWA • Tokyo / Osaka / Yokohama</p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              onClick={() => setSimulatedOffline(!simulatedOffline)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 border ${
                simulatedOffline ? 'bg-amber-500 text-slate-950 border-amber-400' : 'bg-emerald-600/90 text-white border-emerald-400'
              }`}
            >
              {simulatedOffline ? <WifiOff className="w-3.5 h-3.5" /> : <Wifi className="w-3.5 h-3.5" />}
              {simulatedOffline ? 'PWA Offline Mode' : 'PWA Online'}
            </button>

            <select
              aria-label="Active CW1 Actor"
              value={actor.id}
              onChange={(e) => setActor(ACTORS.find((a) => a.id === e.target.value) || ACTORS[0])}
              className="bg-slate-800 border border-slate-600 rounded-lg px-3 py-1.5 text-xs font-medium text-white"
            >
              {ACTORS.map((a) => (
                <option key={a.id} value={a.id}>{a.label} — {a.name}</option>
              ))}
            </select>
          </div>
        </div>

        {/* Navigation Tabs Mapping All 5 CW1 Packages */}
        <nav className="max-w-7xl mx-auto px-4 flex overflow-x-auto gap-1 border-t border-slate-700/80">
          {[
            { key: 'knowledge', label: 'Knowledge & IP (UC-01/02/07)', icon: BookOpen },
            { key: 'allocation', label: 'Specialist Allocation (UC-03)', icon: CalendarClock },
            { key: 'inspection', label: 'Offline Inspection PWA (UC-04/05/08)', icon: ClipboardCheck },
            { key: 'identity', label: 'Identity, Walls & Vault (UC-09/10)', icon: ShieldCheck },
            { key: 'analytics', label: 'Privacy Analytics (UC-06)', icon: BarChart3 },
          ].map(({ key, label, icon: Icon }) => (
            <button
              key={key}
              onClick={() => setActiveTab(key as TabKey)}
              className={`px-3.5 py-2.5 text-xs font-semibold flex items-center gap-1.5 whitespace-nowrap border-b-2 transition ${
                activeTab === key
                  ? 'border-crimsonJp text-white bg-white/10'
                  : 'border-transparent text-slate-300 hover:text-white'
              }`}
            >
              <Icon className="w-3.5 h-3.5" /> {label}
            </button>
          ))}
        </nav>
      </header>

      <main className="max-w-7xl w-full mx-auto px-4 py-5 flex-1 space-y-5">
        {banner && (
          <div className={`p-3 rounded-lg border text-sm flex items-center justify-between ${
            banner.type === 'ok' ? 'bg-emerald-50 border-emerald-300 text-emerald-900' : 'bg-rose-50 border-rose-300 text-rose-900'
          }`}>
            <span className="flex items-center gap-2 font-medium">
              {banner.type === 'ok' ? <CheckCircle2 className="w-4 h-4" /> : <AlertTriangle className="w-4 h-4" />}
              {banner.text}
            </span>
            <button onClick={() => setBanner(null)} className="text-xs underline ml-4">Dismiss</button>
          </div>
        )}

        {/* TAB 1: KNOWLEDGE GOVERNANCE (UC-01, UC-02, UC-07) */}
        {activeTab === 'knowledge' && (
          <section className="space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-lg font-bold text-indigoJp">Knowledge Governance & Japan Regional Variants</h2>
                <p className="text-xs text-slate-600">Enforces BR-01 (Append-only SHA-256), BR-02 (Separation of Duties), and BR-03 (Non-destructive Partner IP Withdrawal).</p>
              </div>
              <button onClick={refreshAll} className="text-xs px-3 py-1.5 bg-white border rounded-lg flex items-center gap-1">
                <RefreshCw className="w-3.5 h-3.5" /> Refresh
              </button>
            </div>

            {assets.map((asset) => (
              <div key={asset.assetId} className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <span className="text-xs font-mono text-crimsonJp font-semibold">{asset.canonicalRef}</span>
                    <h3 className="text-base font-bold text-slate-900">{asset.title}</h3>
                  </div>
                  <span className="text-xs px-2.5 py-1 rounded-full bg-indigoJp/10 text-indigoJp font-semibold">{asset.regionScope} • {asset.status}</span>
                </div>

                <div className="grid md:grid-cols-2 gap-3">
                  {asset.versions.map((v: any) => (
                    <div key={v.versionId} className="border rounded-lg p-3 bg-slate-50/70 space-y-2">
                      <div className="flex items-center justify-between">
                        <span className="font-semibold text-sm">{v.versionLabel} ({v.locale})</span>
                        <span className={`text-[11px] font-bold px-2 py-0.5 rounded ${v.isImmutable ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'}`}>
                          {v.isImmutable ? 'IMMUTABLE PUBLISHED' : 'DRAFT IN REVIEW'}
                        </span>
                      </div>
                      <p className="text-[11px] font-mono text-slate-500 break-all">SHA-256: {v.contentHash}</p>

                      <div className="space-y-1.5">
                        {v.sections.map((s: any) => (
                          <div key={s.sectionId} className="bg-white p-2 rounded border text-xs flex items-start justify-between gap-2">
                            <div>
                              <p className="font-semibold text-slate-800">{s.sectionTitle}</p>
                              <p className="text-slate-600">{s.bodyContent}</p>
                              <p className="text-[11px] text-slate-500 mt-1">IP Owner: <strong>{s.ipOwnerName}</strong> • Scope: {s.variantScope}</p>
                            </div>
                            <div className="flex flex-col items-end gap-1">
                              <span className={`text-[10px] font-bold px-1.5 py-0.5 rounded ${s.ipStatus === 'WITHDRAWN' ? 'bg-rose-100 text-rose-800' : 'bg-blue-100 text-blue-800'}`}>
                                {s.ipStatus}
                              </span>
                              {s.ipStatus === 'ACTIVE' && s.ipOwnerName.includes('Kansai') && (
                                <button
                                  onClick={() => handleWithdrawIp(s.sectionId, s.ipOwnerId)}
                                  className="text-[10px] text-crimsonJp underline"
                                >
                                  Withdraw IP (UC-02)
                                </button>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>

                      {!v.isImmutable && (
                        <div className="flex flex-wrap gap-2 pt-2">
                          <button
                            onClick={() => handleReview(v.versionId, v.contentHash)}
                            className="px-3 py-1.5 bg-indigoJp text-white text-xs font-semibold rounded-lg"
                          >
                            Approve Peer Review as {actor.name} (UC-07)
                          </button>
                          <button
                            onClick={() => handlePublish(v.versionId)}
                            className="px-3 py-1.5 bg-emerald-700 text-white text-xs font-semibold rounded-lg"
                          >
                            Publish Immutable Version (UC-01)
                          </button>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </section>
        )}

        {/* TAB 2: SPECIALIST ALLOCATION & SUBSTITUTION (UC-03) */}
        {activeTab === 'allocation' && (
          <section className="grid lg:grid-cols-3 gap-4">
            <div className="bg-white rounded-xl border p-4 shadow-sm space-y-3">
              <h2 className="text-base font-bold text-indigoJp">Atomic Slot Allocation (UC-03)</h2>
              <p className="text-xs text-slate-600">Select Ren Kobayashi (+4 days) to test BR-05 Cert Expiry (422), or submit twice to trigger BR-04 Overlap Conflict (409).</p>
              <div className="space-y-2 text-xs">
                <label className="block font-semibold">Japan Project Workspace</label>
                <select value={allocProjId} onChange={(e) => setAllocProjId(e.target.value)} className="w-full border rounded-lg p-2">
                  {workspaces.map((w) => <option key={w.projectId} value={w.projectId}>{w.displayTitle} ({w.tier})</option>)}
                </select>

                <label className="block font-semibold">Specialist</label>
                <select value={allocSpecId} onChange={(e) => setAllocSpecId(e.target.value)} className="w-full border rounded-lg p-2">
                  {specialists.map((s) => <option key={s.specialistId} value={s.specialistId}>{s.fullName} — {s.homeOffice}</option>)}
                </select>

                <label className="block font-semibold">Required Certification</label>
                <select value={allocCert} onChange={(e) => setAllocCert(e.target.value)} className="w-full border rounded-lg p-2">
                  <option value="JIS-NDT-L3">JIS-NDT-L3 (Ultrasonic NDT)</option>
                  <option value="HV-SAFETY">HV-SAFETY (High Voltage METI)</option>
                  <option value="OFFSHORE-WIND">OFFSHORE-WIND (ClassNK)</option>
                </select>

                <label className="block font-semibold">Booking Offset (Days from Today)</label>
                <input type="number" min={1} max={30} value={allocDaysAhead} onChange={(e) => setAllocDaysAhead(Number(e.target.value))} className="w-full border rounded-lg p-2" />

                <button onClick={handleAllocate} className="w-full py-2 bg-indigoJp text-white font-semibold rounded-lg">
                  Lock Atomic UTC Slot (POST /api/allocations/bookings)
                </button>
              </div>
            </div>

            <div className="lg:col-span-2 space-y-4">
              <div className="bg-white rounded-xl border p-4 shadow-sm space-y-2">
                <h3 className="text-sm font-bold text-indigoJp">Active Bookings & Cascading Substitution (BR-06)</h3>
                {bookings.map((row: any) => (
                  <div key={row.booking.bookingId} className="border rounded-lg p-3 flex flex-wrap items-center justify-between gap-2 text-xs bg-slate-50">
                    <div>
                      <p className="font-bold">Booking #{row.booking.bookingId.slice(0, 8)} • Lock v{row.booking.lockVersion}</p>
                      <p className="text-slate-600">UTC: {new Date(row.booking.slotStart).toUTCString()} → {new Date(row.booking.slotEnd).toUTCString()}</p>
                      <p className="text-slate-500">Status: <strong className="text-indigoJp">{row.booking.bookingStatus}</strong> • Approvals: {row.approvals.map((a: any) => a.revokedAt ? 'REVOKED' : 'APPROVED').join(', ')}</p>
                    </div>
                    <button
                      onClick={() => handleSubstitute(row.booking.bookingId)}
                      className="px-3 py-1.5 bg-crimsonJp text-white font-semibold rounded-lg"
                    >
                      Substitute Specialist & Revoke Permit (BR-06)
                    </button>
                  </div>
                ))}
              </div>

              <div className="bg-white rounded-xl border p-4 shadow-sm space-y-2">
                <h3 className="text-sm font-bold text-indigoJp">Tier-4 Access & Travel Gateway Audit Log</h3>
                {gatewayLog.map((ev) => (
                  <div key={ev.eventId} className="text-xs font-mono border-b py-1.5 flex justify-between">
                    <span className={ev.action.includes('REVOKED') ? 'text-crimsonJp font-bold' : 'text-emerald-700 font-bold'}>{ev.action}</span>
                    <span>{ev.sitePermitCode}</span>
                    <span className="text-slate-500">{new Date(ev.timestamp).toLocaleTimeString()}</span>
                  </div>
                ))}
              </div>
            </div>
          </section>
        )}

        {/* TAB 3: OFFLINE FIELD INSPECTION PWA (UC-04, UC-05, UC-08) */}
        {activeTab === 'inspection' && (
          <section className="grid lg:grid-cols-2 gap-4">
            <div className="bg-white rounded-xl border p-4 shadow-sm space-y-3">
              <div className="flex items-center justify-between">
                <h2 className="text-base font-bold text-indigoJp">Offline Field Inspection Capture (UC-04)</h2>
                <button onClick={handleDownloadOfflinePkg} className="px-3 py-1.5 bg-indigoJp text-white text-xs font-semibold rounded-lg">
                  1. Download OfflinePackage
                </button>
              </div>
              {offlinePkg && (
                <div className="p-2.5 bg-emerald-50 border border-emerald-200 rounded-lg text-xs">
                  <strong>Cached in IndexedDB:</strong> {offlinePkg.projectDisplayTitle} • Pinned Version: {offlinePkg.pinnedAssetVersion?.versionLabel}
                </div>
              )}
              <div className="space-y-2 text-xs">
                <label className="block font-semibold">Japan Inspection Site Location</label>
                <input value={siteLocation} onChange={(e) => setSiteLocation(e.target.value)} className="w-full border rounded-lg p-2" />
                <label className="block font-semibold">Field Observations & Measurements</label>
                <textarea rows={3} value={observations} onChange={(e) => setObservations(e.target.value)} className="w-full border rounded-lg p-2" />
                <label className="block font-semibold">On-Site Client Representative Name</label>
                <input value={clientSignerName} onChange={(e) => setClientSignerName(e.target.value)} className="w-full border rounded-lg p-2" />
                <SignaturePad onSignatureChange={setSigData} />
                <button onClick={handleSealLocalDraft} className="w-full py-2 bg-crimsonJp text-white font-semibold rounded-lg">
                  2. Seal Client-Signed Draft Locally (IndexedDB + UUIDv4 Key)
                </button>
              </div>
            </div>

            <div className="bg-white rounded-xl border p-4 shadow-sm space-y-3">
              <h2 className="text-base font-bold text-indigoJp">Idempotent Sync Queue (UC-05 & BR-09)</h2>
              <p className="text-xs text-slate-600">Click "Sync / Test Retry" twice on the same record to prove BR-09 returns cached 200 OK without duplicating SignedSnapshot.</p>
              {syncQueue.length === 0 ? (
                <p className="text-xs text-slate-500 italic">No local drafts queued yet. Seal a draft on the left to test offline sync.</p>
              ) : syncQueue.map((item) => (
                <div key={item.idempotencyKey} className="border rounded-lg p-3 bg-slate-50 text-xs space-y-1.5">
                  <div className="flex justify-between font-semibold">
                    <span>{item.siteLocation}</span>
                    <span className={item.status === 'SYNCED' ? 'text-emerald-700' : 'text-amber-700'}>{item.status}</span>
                  </div>
                  <p className="font-mono text-[11px] text-slate-500">idempotencyKey: {item.idempotencyKey}</p>
                  {item.lastReceipt && <p className="text-emerald-800 font-medium">{item.lastReceipt}</p>}
                  <button
                    onClick={() => handleSyncItem(item)}
                    className="px-3 py-1 bg-indigoJp text-white rounded font-semibold"
                  >
                    {item.status === 'SYNCED' ? 'Test Duplicate Network Retry (BR-09)' : 'Sync to Server (POST /api/inspections/sync)'}
                  </button>
                </div>
              ))}
            </div>
          </section>
        )}

        {/* TAB 4: IDENTITY, ETHICAL WALLS & IMMUTABLE EVIDENCE VAULT (UC-09, UC-10) */}
        {activeTab === 'identity' && (
          <section className="space-y-4">
            <div className="bg-white rounded-xl border p-4 shadow-sm flex flex-wrap items-center justify-between gap-3">
              <div>
                <h2 className="text-base font-bold text-indigoJp flex items-center gap-2"><Globe className="w-4 h-4" /> Tier-4 Corporate Feed & Outage Simulator (UC-09 / BR-10 / BR-11)</h2>
                <p className="text-xs text-slate-600">Switch actor to <strong>Partner Engineer</strong> to inspect Ethical Wall masking (<code>[Restricted Engagement]</code>), or simulate HR/Client revocations.</p>
              </div>
              <button
                onClick={toggleOutage}
                className={`px-3.5 py-2 rounded-lg text-xs font-bold ${outageActive ? 'bg-crimsonJp text-white' : 'bg-slate-800 text-white'}`}
              >
                {outageActive ? 'External Feed Outage: ACTIVE (Fail-Closed on RESTRICTED)' : 'Simulate External Feed Outage (BR-11)'}
              </button>
            </div>

            <div className="grid lg:grid-cols-2 gap-4">
              <div className="bg-white rounded-xl border p-4 shadow-sm space-y-2">
                <h3 className="text-sm font-bold text-indigoJp">Japan Project Workspaces (Viewer-Scoped Masking — BR-07)</h3>
                {workspaces.map((w) => (
                  <div key={w.projectId} className="border rounded-lg p-3 text-xs flex justify-between items-center">
                    <div>
                      <p className="font-bold flex items-center gap-1.5">
                        {w.masked && <Lock className="w-3.5 h-3.5 text-crimsonJp" />}
                        {w.displayTitle}
                      </p>
                      <p className="text-slate-600">{w.siteLocation} • Client: {w.clientName}</p>
                    </div>
                    <span className={`px-2 py-0.5 rounded font-bold ${w.tier === 'RESTRICTED' ? 'bg-rose-100 text-rose-800' : 'bg-slate-100 text-slate-700'}`}>
                      {w.tier}
                    </span>
                  </div>
                ))}

                <h3 className="text-sm font-bold text-indigoJp pt-3">Authority Precedence Simulator (BR-10)</h3>
                {identities.slice(0, 5).map((id) => (
                  <div key={id.identityId} className="border rounded-lg p-2.5 text-xs flex flex-wrap items-center justify-between gap-2">
                    <div>
                      <p className="font-bold">{id.fullName} ({id.primaryRole})</p>
                      <p className="text-[11px] text-slate-500">Status: <strong>{id.status}</strong></p>
                    </div>
                    <div className="flex gap-1.5">
                      <button onClick={() => toggleFeed(id.identityId, 'CLIENT_AUTH', false)} className="px-2 py-1 bg-rose-100 text-rose-800 rounded font-semibold">Revoke Client Auth</button>
                      <button onClick={() => toggleFeed(id.identityId, 'CLIENT_AUTH', true)} className="px-2 py-1 bg-emerald-100 text-emerald-800 rounded font-semibold">Restore</button>
                    </div>
                  </div>
                ))}
              </div>

              <div className="bg-white rounded-xl border p-4 shadow-sm space-y-3">
                <h3 className="text-sm font-bold text-indigoJp flex items-center gap-1.5"><FileText className="w-4 h-4" /> Immutable Operational Evidence Vault (UC-10)</h3>
                {inspections.map((row: any) => (
                  <div key={row.evidence.inspectionId} className="border rounded-lg p-3 text-xs flex items-center justify-between bg-slate-50">
                    <div>
                      <p className="font-bold">{row.signedSnapshot?.siteLocation || 'Inspection'}</p>
                      <p className="text-slate-600">Signer: {row.signedSnapshot?.clientSignerName} • State: {row.evidence.syncState}</p>
                    </div>
                    <button
                      onClick={() => handleLoadEvidence(row.evidence.inspectionId)}
                      className="px-3 py-1.5 bg-indigoJp text-white rounded-lg font-semibold"
                    >
                      Verify & Export Bundle
                    </button>
                  </div>
                ))}
                {evidenceBundle && (
                  <pre className="bg-slate-900 text-emerald-300 p-3 rounded-lg text-[11px] overflow-x-auto max-h-72">
                    {JSON.stringify(evidenceBundle, null, 2)}
                  </pre>
                )}
              </div>
            </div>
          </section>
        )}

        {/* TAB 5: PRIVACY-SAFE GOVERNANCE ANALYTICS (UC-06; BR-12) */}
        {activeTab === 'analytics' && (
          <section className="space-y-4">
            <div className="bg-white rounded-xl border p-4 shadow-sm flex flex-wrap items-center justify-between gap-2">
              <div>
                <h2 className="text-base font-bold text-indigoJp">Director Governance Analytics & k-Anonymity (UC-06 / BR-12)</h2>
                <p className="text-xs text-slate-600">{metricsData?.privacyPolicy}</p>
              </div>
              <button
                onClick={async () => {
                  try {
                    await apiRequest('/api/metrics/governance?region=ALL&minK=5&adHocClientSlice=true');
                  } catch (e: any) {
                    notify('err', `[${e.ruleCode}] ${e.message}`);
                  }
                }}
                className="px-3 py-1.5 bg-crimsonJp text-white text-xs font-semibold rounded-lg"
              >
                Test Ad-Hoc Single-Client Differencing Attack (Blocked by BR-12)
              </button>
            </div>

            <div className="grid md:grid-cols-3 gap-4">
              {metricsData?.snapshots?.map((s: any) => (
                <div key={s.reportId} className={`rounded-xl border p-4 shadow-sm space-y-2 ${s.suppressed ? 'bg-amber-50 border-amber-300' : 'bg-white'}`}>
                  <h3 className="font-bold text-sm text-indigoJp">{s.regionCode}</h3>
                  <p className="text-[11px] font-mono text-slate-500">Frozen Hash: {s.frozenHash.slice(0, 18)}...</p>
                  {s.suppressed ? (
                    <p className="text-xs text-amber-900 font-semibold pt-2">{s.suppressionNote}</p>
                  ) : (
                    <div className="grid grid-cols-2 gap-2 pt-2 text-xs">
                      <div className="bg-slate-50 p-2 rounded border">
                        <p className="text-slate-500">DerivedReuse Rate</p>
                        <p className="text-lg font-bold text-indigoJp">{s.derivedReuseRatePct}%</p>
                      </div>
                      <div className="bg-slate-50 p-2 rounded border">
                        <p className="text-slate-500">Avg Allocation</p>
                        <p className="text-lg font-bold text-emerald-700">{s.avgAllocationHours}h</p>
                      </div>
                      <div className="col-span-2 text-[11px] text-slate-600">Cohort size n = {s.cohortSize} (k ≥ 5 satisfied)</div>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}
      </main>
    </div>
  );
}
