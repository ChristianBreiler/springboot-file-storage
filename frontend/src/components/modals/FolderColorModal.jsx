import {createPortal} from "react-dom";
import {X} from "lucide-react";
import {useTranslation} from "react-i18next";
import ColorOption from "../DashboardComponents/ColorOption";

const FolderColorModal = ({isOpen, onClose, currentFolderName, folderUuid, onColorChange}) => {
    const {t} = useTranslation();

    if (!isOpen) return null;

    return createPortal(
        <div className="fixed inset-0 z-9999 flex items-center justify-center p-4">
            <div
                className="absolute inset-0 bg-slate-950/60 backdrop-blur-sm"
                onClick={onClose}
            />
            <div
                role="dialog"
                aria-modal="true"
                aria-labelledby="folder-color-title"
                className="relative w-full max-w-md transform rounded-3xl bg-slate-900 p-8 shadow-2xl ring-1 ring-slate-800 animate-in fade-in zoom-in duration-200">
                <div className="flex justify-between items-start gap-4 mb-6">
                    <div className="min-w-0">
                        <h2 id="folder-color-title" className="text-xl font-bold text-white">{t('changeColor')}</h2>
                        <p className="mt-1 text-sm text-slate-400 truncate">{currentFolderName}</p>
                    </div>
                    <button
                        type="button"
                        onClick={onClose}
                        aria-label={t('cancel')}
                        className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-xl transition-colors">
                        <X size={20}/>
                    </button>
                </div>
                <ColorOption
                    folderUuid={folderUuid}
                    onChange={(color) => {
                        onColorChange(color);
                        onClose();
                    }}
                />
            </div>
        </div>,
        document.body
    );
};

export default FolderColorModal;
