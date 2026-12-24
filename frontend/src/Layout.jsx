import Sidebar from "./components/Layout/Sidebar";
import Header from "./components/Layout/Header";
import { Outlet, useLocation } from "react-router-dom";
import { useEffect, useRef } from "react";

function Layout() {
  const mainRef = useRef(null);
  const { pathname, search } = useLocation();

  // Only <main> scrolls, so jump back to its top when the page (or ?page=) changes
  useEffect(() => {
    mainRef.current?.scrollTo({ top: 0 });
  }, [pathname, search]);

  return (
    <div className="flex h-screen w-full overflow-hidden bg-gray-50">
      <Sidebar />
      <div className="flex min-w-0 flex-1 flex-col">
        <Header />
        <main ref={mainRef} className="flex-1 overflow-y-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

export default Layout;
