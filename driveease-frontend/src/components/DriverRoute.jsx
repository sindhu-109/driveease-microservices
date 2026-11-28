import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/useAuth';

export default function DriverRoute({ children }) {
  const { isAuthenticated, isDriver, isAdmin } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return isDriver ? children : <Navigate to={isAdmin ? '/admin' : '/dashboard'} replace />;
}
