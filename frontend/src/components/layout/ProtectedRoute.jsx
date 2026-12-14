import { Navigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export function ProtectedRoute({ children }) {
  const { recruiter, loading } = useAuth();
  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm text-[#724424]">
        Loading SkillChecker workspace...
      </div>
    );
  }
  return recruiter ? children : <Navigate to="/login" replace />;
}
