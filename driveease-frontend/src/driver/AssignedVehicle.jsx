import { useEffect, useState } from 'react';
import { getMyAssignedVehicles } from '../services/vehicleService';
import Loading from '../components/Loading';
import ErrorMessage from '../components/ErrorMessage';
import StatusBadge from '../components/StatusBadge';

export default function AssignedVehicle() {
  const [vehicles, setVehicles] = useState(null); const [error, setError] = useState('');
  useEffect(() => { getMyAssignedVehicles().then(setVehicles).catch(() => setError('Could not load assigned vehicles.')); }, []);
  return <div className="page"><div className="page-header"><div><h1 className="page-title">My Assigned Vehicle</h1><p className="page-subtitle">Vehicles assigned to your driver account.</p></div></div>
    {error && <ErrorMessage message={error} />}{!error && !vehicles && <Loading message="Loading assigned vehicles…" />}
    {vehicles?.length === 0 && <div className="empty-state">No vehicle assigned</div>}
    {vehicles?.map(v => <article className="detail-card" key={v.vehicleId}><div className="detail-header"><div className="detail-header-text"><h2 className="detail-title">{v.model} ({v.type})</h2><p>Vehicle ID: {v.vehicleId}</p></div><StatusBadge status={v.availabilityStatus} /></div><div className="detail-body"><p>Registration: {v.registrationNumber || 'Not provided'}</p><p>Rental price: ${Number(v.rentalPrice).toFixed(2)} / day</p></div></article>)}
  </div>;
}
