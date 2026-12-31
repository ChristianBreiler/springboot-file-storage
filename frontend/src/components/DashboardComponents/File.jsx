import {File as FileIcon, FileImage, FileText, Info, MoreVertical, Pencil, Trash2, Undo2} from "lucide-react";
import {useEffect, useMemo, useRef, useState} from "react";
import DeleteFileModal from "../modals/DeleteFileModal";
import RestoreFileModal from "../modals/RestoreFileModal";
import RenameFileModal from "../modals/RenameFileModal";
import {useDraggable} from "@dnd-kit/core";
import {useTranslation} from "react-i18next";
import MetadataModal from "../modals/MetaDataModal.jsx";
import DragHandle from "./DragHandle";
import useImageThumbnail from "../../utils/useImageThumbnail";

const getIconConfig = (filetype, cardLayout) => {
    const iconSize = cardLayout ? 56 : 28;
    switch (filetype) {
        case "PDF":
            return {icon: <FileText size={iconSize}/>, color: "text-red-500", bg: "bg-red-50"};
        case "JPG":
        case "PNG":
            return {icon: <FileImage size={iconSize}/>, color: "text-blue-500", bg: "bg-blue-50"};
        default:
            return {icon: <FileIcon size={iconSize}/>, color: "text-slate-500", bg: "bg-slate-50"};
    }
};

const layoutClasses = (cardLayout) => cardLayout
    ? "flex flex-col items-center justify-center p-4 rounded-2xl text-center"
    : "flex items-center justify-between p-3 rounded-xl mb-2";

const handleClasses = (cardLayout) => cardLayout ? "absolute top-2 left-2" : "mr-2";

const previewClasses = (cardLayout) => cardLayout ? "h-32 w-full mt-7" : "h-14 w-14";

const FileInfo = ({originalFilename, size, filetype, cardLayout, thumbnailUrl}) => {
    const iconConfig = useMemo(() => getIconConfig(filetype, cardLayout), [filetype, cardLayout]);

    return (
        <div className={`flex items-center min-w-0 ${cardLayout ? "flex-col gap-3 w-full" : "gap-4 flex-1"}`}>
            <div
                className={`${previewClasses(cardLayout)} flex shrink-0 items-center justify-center rounded-lg overflow-hidden ${iconConfig.bg} ${iconConfig.color}`}>
                {thumbnailUrl
                    ? <img src={thumbnailUrl} alt="" draggable={false} className="h-full w-full object-cover"/>
                    : iconConfig.icon}
            </div>
            <div className={`flex flex-col min-w-0 ${cardLayout ? "items-center" : ""}`}>
        <span className={`text-sm font-semibold text-slate-700 truncate ${cardLayout ? "max-w-[140px]" : ""}`}>
          {originalFilename}
        </span>
                <div className="flex items-center gap-2 text-[11px] text-slate-400">
                    <span className="uppercase font-bold">{filetype}</span>
                </div>
            </div>
        </div>
    );
};

export const FileDragPreview = ({cardLayout, ...file}) => (
    <div className={`bg-white border border-blue-500 shadow-2xl cursor-grabbing ${layoutClasses(cardLayout)} ${cardLayout ? "relative" : ""}`}>
        <DragHandle isDragging className={handleClasses(cardLayout)}/>
        <FileInfo {...file} cardLayout={cardLayout}/>
    </div>
);

const File = ({uuid, originalFilename, size, filetype, isDeleted, cardLayout, draggable = false, onClick}) => {
    const [isDropdownOpen, setIsDropdownOpen] = useState(false);
    const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
    const [isRestoreModalOpen, setIsRestoreModalOpen] = useState(false);
    const [isRenameOpen, setIsRenameOpen] = useState(false);
    const [isMetadataModalOpen, setIsMetadataModalOpen] = useState(false);
    const dropdownRef = useRef(null);
    const {t} = useTranslation();

    const thumbnailUrl = useImageThumbnail(uuid, filetype);

    const {listeners, setNodeRef, setActivatorNodeRef, isDragging} = useDraggable({
        id: uuid,
        data: {originalFilename, size, filetype, thumbnailUrl},
    });

    useEffect(() => {
        const handleClickOutside = (event) => {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) setIsDropdownOpen(false);
        };
        document.addEventListener("mousedown", handleClickOutside);
        return () => document.removeEventListener("mousedown", handleClickOutside);
    }, []);

    const trimFileName = (name) => {
        return name.split('.').slice(0, -1).join('.');
    }

    return (
        <>
            <div
                ref={setNodeRef}
                className={`group bg-white border transition-[border-color,box-shadow,opacity] relative cursor-pointer ${isDragging ? "opacity-40 border-dashed border-blue-300" : "border-slate-100 hover:border-blue-200 hover:shadow-sm"
                } ${layoutClasses(cardLayout)}`}
                onClick={() => onClick(uuid)}
            >
                {draggable && (
                    <DragHandle handleRef={setActivatorNodeRef} listeners={listeners} isDragging={isDragging}
                                className={handleClasses(cardLayout)}/>
                )}
                <FileInfo originalFilename={originalFilename} size={size} filetype={filetype} cardLayout={cardLayout}
                          thumbnailUrl={thumbnailUrl}/>
                <div className={`${cardLayout ? "absolute top-2 right-2" : "relative"}`} ref={dropdownRef}
                     onClick={(e) => e.stopPropagation()}>
                    <button
                        onClick={(e) => {
                            e.stopPropagation();
                            setIsDropdownOpen(!isDropdownOpen);
                        }}
                        className="p-2 text-slate-400 hover:text-slate-600 hover:bg-slate-50 rounded-lg transition-colors"
                    >
                        <MoreVertical size={16}/>
                    </button>
                    {isDropdownOpen && (
                        <div
                            className="absolute right-0 mt-2 w-48 bg-white border border-slate-100 rounded-xl shadow-xl z-50 py-1">
                            <button
                                onClick={() => {
                                    setIsDeleteModalOpen(true);
                                    setIsDropdownOpen(false);
                                }}
                                className="w-full flex items-center gap-2 px-4 py-2 text-sm text-red-600 hover:bg-red-50 transition-colors"
                            >
                                <Trash2 size={14}/> {isDeleted ? t('deleteFileForever') : t('delete')}
                            </button>
                            {!isDeleted && (
                                <button
                                    className="flex items-center gap-2 w-full px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 transition-colors"
                                    onClick={(e) => {
                                        e.preventDefault();
                                        e.stopPropagation();
                                        setIsDropdownOpen(false);
                                        setIsRenameOpen(true);
                                    }}
                                >
                                    <Pencil size={14}/> {t('rename')}
                                </button>
                            )}
                            {isDeleted && (
                                <button
                                    onClick={() => {
                                        setIsRestoreModalOpen(true);
                                        setIsDropdownOpen(false);
                                    }}
                                    className="w-full flex items-center gap-2 px-4 py-2 text-sm text-slate-600 hover:bg-slate-50 transition-colors"
                                >
                                    <Undo2 size={14}/> {t('restoreFile')}
                                </button>
                            )}
                            <button
                                className="flex items-center gap-2 w-full px-4 py-2.5 text-xs font-medium text-red-400 hover:bg-red-500/10"
                                onClick={(e) => {
                                    e.preventDefault();
                                    e.stopPropagation();
                                    setIsDropdownOpen(false);
                                    setIsMetadataModalOpen(true)
                                }}
                            >
                                <Info size={14}/> {t('metadata')}
                            </button>
                        </div>
                    )}
                </div>
            </div>
            <DeleteFileModal isOpen={isDeleteModalOpen} onClose={() => setIsDeleteModalOpen(false)}
                             originalFilename={originalFilename} fileUuid={uuid} isDeleted={isDeleted}/>
            {isDeleted && <RestoreFileModal isOpen={isRestoreModalOpen} onClose={() => setIsRestoreModalOpen(false)}
                                            originalFilename={originalFilename} uuid={uuid}/>}
            {isRenameOpen && <RenameFileModal isOpen={isRenameOpen} onClose={() => setIsRenameOpen(false)}
                                              currentFileName={trimFileName(originalFilename)} fileUuid={uuid}
                                              filetype={filetype}/>}
            {isMetadataModalOpen &&
                <MetadataModal isOpen={isMetadataModalOpen} onClose={() => setIsMetadataModalOpen(false)
                } fileUuid={uuid}/>}
        </>
    );
};

export default File;