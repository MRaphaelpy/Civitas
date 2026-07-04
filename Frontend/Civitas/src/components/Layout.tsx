import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';

const Layout = () => {
  return (
    <div className="flex min-h-screen bg-[var(--color-my-background)]">
      <Sidebar />
      <main className="flex-1 max-w-full overflow-hidden p-6 md:p-8">
        <Outlet />
      </main>
    </div>
  );
};

export default Layout;
