import { Routes, Route, NavLink, Navigate } from 'react-router-dom';
import { LayoutDashboard, Users, Layers, Megaphone, BarChart3 } from 'lucide-react';
import Dashboard from './components/Dashboard';
import Customers from './components/Customers';
import Segments from './components/Segments';
import Campaigns from './components/Campaigns';
import CampaignDetail from './components/CampaignDetail';

const navItems = [
  { path: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { path: '/customers', label: 'Customers', icon: Users },
  { path: '/segments', label: 'Segments', icon: Layers },
  { path: '/campaigns', label: 'Campaigns', icon: Megaphone },
];

export default function App() {
  return (
    <div className="app-layout">
      {/* Sidebar */}
      <aside className="sidebar">
        <div className="sidebar-brand" style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-start', gap: '8px' }}>
          <img src="/Xeno_logo.jpg" alt="Xeno Logo" style={{ height: '40px', borderRadius: '4px' }} />
          <div>
            <h1 style={{ margin: 0 }}>Xeno CRM</h1>
            <span style={{ fontSize: '12px', opacity: 0.8 }}>Shopper Engagement</span>
          </div>
        </div>
        <nav className="sidebar-nav">
          {navItems.map(({ path, label, icon: Icon }) => (
            <NavLink key={path} to={path} className={({ isActive }) => isActive ? 'active' : ''}>
              <Icon />
              {label}
            </NavLink>
          ))}
        </nav>
      </aside>

      {/* Main Content */}
      <main className="main-content">
        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/customers" element={<Customers />} />
          <Route path="/segments" element={<Segments />} />
          <Route path="/campaigns" element={<Campaigns />} />
          <Route path="/campaigns/:id" element={<CampaignDetail />} />
        </Routes>
      </main>
    </div>
  );
}
