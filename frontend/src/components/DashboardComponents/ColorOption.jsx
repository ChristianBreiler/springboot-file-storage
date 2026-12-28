import {useEffect, useState} from "react";
import api from "../../api/axiosConfig.js";
import {useTranslation} from "react-i18next";
import {getFolderColorClass} from "../../utils/folderColors";

const ColorOption = ({folderUuid, onChange}) => {

    const [colorOptions, setColorOptions] = useState([]);
    const [folderColor, setFolderColor] = useState(null);
    const [saving, setSaving] = useState(false);
    const {t} = useTranslation();

    useEffect(() => {
        const controller = new AbortController();

        const getColorOptions = async () => {
            try {
                const res = await api.get("/colors", {signal: controller.signal});
                setColorOptions(res.data);
            } catch (error) {
                if (error.name !== "CanceledError") console.error(error);
            }
        };

        const getFolderColor = async () => {
            setFolderColor(null);
            try {
                const res = await api.get(`/colors/${folderUuid}`, {signal: controller.signal});
                setFolderColor(res.data.value);
            } catch (error) {
                // The backend answers 404 when the folder has no color yet
                if (error.name !== "CanceledError" && error.response?.status !== 404) console.error(error);
            }
        };

        getColorOptions();
        getFolderColor();

        return () => controller.abort();
    }, [folderUuid]);

    const handleSelect = async (color) => {
        if (saving || color === folderColor) return;

        const previousColor = folderColor;
        setFolderColor(color);
        setSaving(true);
        try {
            await api.post(`/folders/change_color/${folderUuid}`, {color});
            onChange?.(color);
        } catch (error) {
            console.error(error);
            setFolderColor(previousColor);
        } finally {
            setSaving(false);
        }
    };

    return (
        <div role="radiogroup" aria-label={t('folderColor')} style={{display: "flex", gap: 16, justifyContent: "center"}}>
            {colorOptions.map((opt) => (
                <button
                    key={opt.value}
                    type="button"
                    role="radio"
                    aria-checked={folderColor === opt.value}
                    aria-label={t(`colors.${opt.value}`)}
                    title={t(`colors.${opt.value}`)}
                    disabled={saving}
                    onClick={() => handleSelect(opt.value)}
                    className={getFolderColorClass(opt.value)}
                    style={{
                        width: 40,
                        height: 40,
                        borderRadius: "50%",
                        background: "currentColor",
                        border: folderColor === opt.value ? "3px solid white" : "1px solid transparent",
                        cursor: "pointer",
                    }}
                />
            ))}
        </div>
    );
};

export default ColorOption;
