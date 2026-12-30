import {Move} from "lucide-react";
import {useTranslation} from "react-i18next";

/**
 * Renders a draggable handle control for moving a file or folder
 */
const DragHandle = ({handleRef, listeners, isDragging = false, className = ""}) => {
    const {t} = useTranslation();
    return (
        <span
            ref={handleRef}
            {...listeners}
            title={t('dragToMove')}
            onClick={(e) => e.stopPropagation()}
            className={`flex shrink-0 items-center justify-center px-1 py-2 rounded-lg touch-none select-none text-slate-300 hover:text-slate-600 hover:bg-slate-100 transition-colors ${isDragging ? "cursor-grabbing" : "cursor-grab"} ${className}`}
        >
            <Move size={16}/>
        </span>
    );
};

export default DragHandle;
