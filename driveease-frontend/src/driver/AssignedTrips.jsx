import { useEffect, useState } from 'react';
import { getMyAssignedTrips, startBooking, returnVehicle } from '../services/bookingService';
import Loading from '../components/Loading'; import ErrorMessage from '../components/ErrorMessage'; import StatusBadge from '../components/StatusBadge';
import { extractError } from '../utils/errorUtils';

export default function AssignedTrips() {
  const [trips, setTrips] = useState(null); const [error, setError] = useState(''); const [working, setWorking] = useState(null);
  const load = () => getMyAssignedTrips().then(setTrips).catch(() => setError('Could not load assigned trips.'));
  useEffect(() => { load(); }, []);
  const act = async (trip, action) => { setError(''); setWorking(trip.bookingId); try { if (action === 'start') await startBooking(trip.bookingId); else await returnVehicle(trip.bookingId); await load(); } catch (e) { setError(extractError(e)); } finally { setWorking(null); } };
  return <div className="page"><div className="page-header"><div><h1 className="page-title">My Assigned Trips</h1><p className="page-subtitle">Trips assigned to your driver account.</p></div></div>
    {error && <ErrorMessage message={error} />}{!trips && !error && <Loading message="Loading assigned trips…" />}
    {trips?.length === 0 && <div className="empty-state">No trips assigned</div>}
    {trips?.map(t => <article className="detail-card" key={t.bookingId}><div className="detail-header"><div className="detail-header-text"><h2 className="detail-title">Trip #{t.bookingId}</h2><p>{t.source} → {t.destination} · {t.passengerCount} passenger(s)</p></div><StatusBadge status={t.status} /></div><div className="detail-body"><p>{t.startDate} to {t.endDate}</p><p>Trip cost: ${Number(t.totalTripCost || 0).toFixed(2)}</p><p>Vehicle: {t.vehicle?.model || `#${t.vehicleId}`} ({t.vehicle?.type || 'Vehicle'}) · Driver: {t.assignedDriverName || t.vehicle?.assignedDriverName || t.assignedDriverId || 'Unassigned'}</p><div className="form-actions">{t.status === 'CONFIRMED' && <button className="btn btn-primary" disabled={working === t.bookingId || new Date(`${t.startDate}T00:00:00`) > new Date(new Date().toDateString())} onClick={() => act(t, 'start')}>Start Trip</button>}{t.status === 'ACTIVE' && <button className="btn btn-primary" disabled={working === t.bookingId} onClick={() => act(t, 'complete')}>Complete Trip</button>}</div></div></article>)}
  </div>;
}
