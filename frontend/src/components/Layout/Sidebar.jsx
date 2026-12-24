import {useState} from "react";
import {Trash, FolderOpen, FolderX, ChevronLeft, ChevronRight} from "lucide-react";
import {Link, useLocation} from "react-router-dom";
import StorageBar from "../DashboardComponents/StorageBar";
import {useTranslation} from "react-i18next";
import FolderTree from "../DashboardComponents/FolderTree.jsx";

const Sidebar = () => {
    const [isExpanded, setIsExpanded] = useState(true);
    const location = useLocation();
    const {t} = useTranslation();

    const isActive = (path) => location.pathname === path;

    const navLinkClass = (path) => `
    flex items-center gap-3 px-3 py-2.5 rounded-xl transition-all duration-200 group
    ${isActive(path) ? "bg-blue-600/10 text-blue-400" : "hover:bg-slate-900 hover:text-slate-100 text-slate-400"}
    ${!isExpanded && "justify-center px-0"}
  `;

    return (
        <aside
            className={`h-screen shrink-0 bg-slate-950 flex flex-col border-r border-slate-800 transition-all duration-300 ${isExpanded ? "w-64" : "w-20"}`}>
            <div className={`h-16 flex items-center px-6 gap-3 ${!isExpanded && "justify-center px-0"}`}>
                <Link to="/" className={navLinkClass("/")}>
                    <div className="w-8 h-8 rounded-lg shrink-0 flex items-center justify-center text-white">
                        <FolderOpen size={20}/>
                    </div>
                    {isExpanded &&
                        <span className="text-white font-semibold tracking-tight truncate">File Storage</span>}
                </Link>
            </div>
            <nav className="flex-1 min-h-0 overflow-y-auto px-4 py-6 space-y-1">
                {isExpanded && (
                    <p className="px-3 text-[10px] font-bold uppercase tracking-widest text-slate-500 mb-4">
                        {t('mainMenu')}
                    </p>
                )}
                <Link to="/files" className={navLinkClass("/files")}>
                    <FolderOpen size={18} className="shrink-0"/>
                    {isExpanded && <span className="text-sm font-medium">{t('allFiles')}</span>}
                </Link>
                <Link to="/deleted_files" className={navLinkClass("/deleted_files")}>
                    <Trash size={18} className="shrink-0"/>
                    {isExpanded && <span className="text-sm font-medium">{t('trash')}</span>}
                </Link>
                <Link to="/deleted_folders" className={navLinkClass("/deleted_folders")}>
                    <FolderX size={18} className="shrink-0"/>
                    {isExpanded && <span className="text-sm font-medium">{t('deletedFolders')}</span>}
                </Link>
                <FolderTree isSidebarExpanded={isExpanded} />
            </nav>
            <div className="p-4 border-t border-slate-900 space-y-4">
                {isExpanded && <StorageBar/>}
                <button
                    onClick={() => setIsExpanded(!isExpanded)}
                    className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl transition-all duration-200 text-slate-400 hover:bg-slate-900 hover:text-slate-100 justify-center"
                >
                    {isExpanded ? (
                        <>
                            <ChevronLeft size={18}/>
                        </>
                    ) : (
                        <ChevronRight size={18}/>
                    )}
                </button>
            </div>
        </aside>
    );
};

export default Sidebar;