import {useEffect, useState} from "react";
import {createPortal} from "react-dom";
import api from "../../api/axiosConfig";
import {X, FileText, Loader2} from "lucide-react";
import {useTranslation} from "react-i18next";

const MetadataModal = ({isOpen, onClose, fileUuid}) => {
    const [loading, setLoading] = useState(false);
    const [metadata, setMetadata] = useState(null);
    const {t} = useTranslation();

    useEffect(() => {
        if (!isOpen) return;

        setLoading(true);

        const getMetadata = async () => {
            try {
                const res = await api.get(`metadata/${fileUuid}`, {});
                setMetadata(res.data);
            } catch (error) {
                if (error.name !== "CanceledError") console.error(error);
            } finally {
                setLoading(false);
            }
        };
        getMetadata();
    }, []);

    if (!isOpen) return null;

    const formatSize = (bytes) => {
        if (!bytes) return "0 Bytes";
        const k = 1024;
        const sizes = ["Bytes", "KB", "MB", "GB"];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + " " + sizes[i];
    };

    return createPortal(
        <div className="fixed inset-0 z-9999 flex items-center justify-center p-4">
            <div
                className="absolute inset-0 bg-slate-950/40 backdrop-blur-md"
                onClick={onClose}
            />
            <div
                className="relative w-full max-w-md transform rounded-4xl bg-slate-900 border border-slate-800 p-8
                        shadow-2xl animate-in fade-in zoom-in-95 duration-200">
                <div className="flex justify-between items-start mb-6">
                    <div className="p-3 rounded-2xl bg-slate-800">
                        <FileText className="text-slate-200" size={28}/>
                    </div>
                    <button
                        onClick={onClose}
                        className="p-2 text-slate-500 hover:text-white hover:bg-slate-800 rounded-full transition-all"
                    >
                        <X size={20}/>
                    </button>
                </div>
                <div className="space-y-4 mb-8">
                    <h2 className="text-2xl font-bold text-white tracking-tight">
                        {t('fileMetadata')}
                    </h2>
                    {loading && !metadata ? (
                        <div className="flex items-center gap-2 text-slate-400">
                            <Loader2 className="w-4 h-4 animate-spin"/>
                            <span>{t('loadingMetadata')}</span>
                        </div>
                    ) : metadata ? (
                        <ul className="divide-y divide-slate-800 rounded-2xl border border-slate-800 bg-slate-950/40">
                            <li className="flex justify-between gap-4 px-4 py-3 text-sm">
                                <span className="text-slate-500">{t('fileName')}</span>
                                <span className="text-slate-100 font-medium truncate text-right">
                                    {metadata.originalFileName ?? "–"}
                                </span>
                            </li>
                            <li className="flex justify-between gap-4 px-4 py-3 text-sm">
                                <span className="text-slate-500">{t('size')}</span>
                                <span className="text-slate-100 font-medium truncate text-right">
                                    {metadata.size != null ? formatSize(metadata.size) : "–"}
                                </span>
                            </li>
                            <li className="flex justify-between gap-4 px-4 py-3 text-sm">
                                <span className="text-slate-500">{t('created')}</span>
                                <span className="text-slate-100 font-medium truncate text-right">
                                    {metadata.createdAt ?? "–"}
                                </span>
                            </li>
                            <li className="flex justify-between gap-4 px-4 py-3 text-sm">
                                <span className="text-slate-500">{t('type')}</span>
                                <span className="text-slate-100 font-medium truncate text-right">
                                    {metadata.filetype ?? "–"}
                                </span>
                            </li>
                        </ul>
                    ) : (
                        <p className="text-sm text-slate-500">{t('noMetadata')}</p>
                    )}
                </div>
            </div>
        </div>,
        document.body
    );
};

export default MetadataModal;