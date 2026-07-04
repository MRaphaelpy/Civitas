import { NavLink } from 'react-router-dom';
import { LayoutDashboard, Map, MapPin, Menu, X } from 'lucide-react';
import { useState } from 'react';

const Sidebar = () => {
  const [isOpen, setIsOpen] = useState(false);

  const toggleSidebar = () => setIsOpen(!isOpen);

  const navLinks = [
    { to: '/', label: 'Dashboard', icon: <LayoutDashboard size={24} /> },
    { to: '/ocorrencias', label: 'Ocorrências', icon: <MapPin size={24} /> },
    { to: '/mapa', label: 'Mapa de Calor', icon: <Map size={24} /> },
  ];

  return (
    <>
      <button
        onClick={toggleSidebar}
        className="md:hidden fixed top-4 right-4 z-50 p-2 rounded-full bg-[var(--color-my-primary-container)] text-[var(--color-my-on-primary-container)] shadow-md"
      >
        {isOpen ? <X size={24} /> : <Menu size={24} />}
      </button>

      {isOpen && (
        <div 
          className="md:hidden fixed inset-0 bg-black/30 z-40"
          onClick={toggleSidebar}
        />
      )}

      <aside
        className={`fixed md:sticky top-0 h-screen w-72 bg-[var(--color-my-surface)] border-r border-[#E7E0EC] flex flex-col pt-8 pb-4 transition-transform duration-300 ease-in-out z-40 ${
          isOpen ? 'translate-x-0' : '-translate-x-full md:translate-x-0'
        }`}
      >
        <div className="px-6 mb-8">
          <h1 className="text-2xl font-bold tracking-tight text-[var(--color-my-primary)]">Civitas</h1>
          <p className="text-sm text-[var(--color-my-on-surface-variant)]">Gestão Urbana</p>
        </div>

        <nav className="flex-1 px-4 space-y-2">
          {navLinks.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={() => setIsOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-4 px-4 py-3 rounded-full transition-colors ${
                  isActive
                    ? 'bg-[var(--color-my-secondary-container)] text-[var(--color-my-on-secondary-container)] font-medium'
                    : 'text-[var(--color-my-on-surface-variant)] hover:bg-[#1C1B1F]/5'
                }`
              }
            >
              {item.icon}
              <span className="text-[16px]">{item.label}</span>
            </NavLink>
          ))}
        </nav>
      </aside>
    </>
  );
};

export default Sidebar;
