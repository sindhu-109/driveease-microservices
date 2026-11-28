import { useEffect, useState } from 'react';
import { useAuth } from '../context/useAuth';
import { getMyAssignedVehicles } from '../services/vehicleService';
import { getMyAssignedTrips } from '../services/bookingService';
import Loading from '../components/Loading';
import ErrorMessage from '../components/ErrorMessage';

export default function DriverDashboard() {
  const { auth } = useAuth();
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => {
    Promise.all([getMyAssignedVehicles(), getMyAssignedTrips()])
      .then(([vehicles, trips]) => setData({ vehicles, trips }))
      .catch(() => setError('Could not load your driver information. Please sign in again if access was denied.'));
  }, []);
  if (error) return <div className="page"><ErrorMessage message={error} /></div>;
  if (!data) return <div className="page"><Loading message="Loading driver dashboard…" /></div>;
  const completed = data.trips.filter(t => t.status === 'COMPLETED').length;
  const pending = data.trips.filter(t => t.status === 'CONFIRMED').length;
  return <div className="page">
    <div className="page-header"><div><h1 className="page-title">Welcome, {auth.username}</h1><p className="page-subtitle">Driver ID: {auth.userId}</p></div></div>
    <div className="stats-grid">
      <Stat label="Assigned vehicles" value={data.vehicles.length} />
      <Stat label="Assigned trips" value={data.trips.length} />
      <Stat label="Pending trips" value={pending} />
      <Stat label="Completed trips" value={completed} />
    </div>
  </div>;
}
function Stat({ label, value }) { return <div className="stat-card stat-card-blue"><div className="stat-info"><p className="stat-value">{value}</p><p className="stat-label">{label}</p></div></div>; }
