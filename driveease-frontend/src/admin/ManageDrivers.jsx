import { useEffect, useState } from 'react';
import { getDrivers, createDriver } from '../services/authService'; import Loading from '../components/Loading'; import ErrorMessage from '../components/ErrorMessage'; import { extractError } from '../utils/errorUtils';
export default function ManageDrivers() {
  const [drivers, setDrivers] = useState(null); const [form, setForm] = useState({ username: '', password: '' }); const [error, setError] = useState(''); const [busy, setBusy] = useState(false);
  const load = () => getDrivers().then(setDrivers).catch(() => setError('Could not load drivers.'));
  useEffect(() => { load(); }, []);
  const submit = async e => { e.preventDefault(); setError(''); setBusy(true); try { await createDriver(form); setForm({ username: '', password: '' }); await load(); } catch (err) { setError(extractError(err)); } finally { setBusy(false); } };
  return <div className="page"><div className="page-header"><div><h1 className="page-title">Manage Drivers</h1><p className="page-subtitle">Create driver accounts using the existing User Service authentication.</p></div></div>
    {error && <ErrorMessage message={error} />}
    <section className="detail-card detail-body"><h2>Create Driver Account</h2><form onSubmit={submit}><div className="form-row"><div className="form-group"><label className="form-label" htmlFor="driver-user">Username</label><input id="driver-user" className="form-input" required maxLength={100} value={form.username} onChange={e => setForm(p => ({ ...p, username: e.target.value }))} /></div><div className="form-group"><label className="form-label" htmlFor="driver-password">Temporary password</label><input id="driver-password" className="form-input" type="password" required minLength={4} value={form.password} onChange={e => setForm(p => ({ ...p, password: e.target.value }))} /></div></div><button className="btn btn-primary" disabled={busy}>{busy ? 'Creating…' : 'Create Driver'}</button></form></section>
    {!drivers && <Loading message="Loading drivers…" />}{drivers && <div className="admin-table-wrapper"><table className="admin-table"><thead><tr><th>Driver ID</th><th>Username</th><th>Role</th></tr></thead><tbody>{drivers.length ? drivers.map(d => <tr key={d.driverId}><td>{d.driverId}</td><td>{d.username}</td><td>{d.role}</td></tr>) : <tr><td colSpan="3" className="table-empty">No drivers created yet.</td></tr>}</tbody></table></div>}
  </div>;
}
