import {useEffect, useState} from "react";
import api from "../api/axiosConfig";

const useImageThumbnail = (uuid, filetype) => {
    const [url, setUrl] = useState(null);
    const isImage = ["PNG", "JPG"].includes(filetype);

    useEffect(() => {
        if (!isImage) return;

        let objectUrl;
        let unmounted = false;

        api.get(`/files/show_image/${uuid}`, {responseType: "blob"})
            .then((res) => {
                if (unmounted) return;
                objectUrl = URL.createObjectURL(res.data);
                setUrl(objectUrl);
            })
            .catch((err) => console.error("Could not load thumbnail", err));

        return () => {
            unmounted = true;
            if (objectUrl) URL.revokeObjectURL(objectUrl);
            setUrl(null);
        };
    }, [uuid, isImage]);

    return url;
};

export default useImageThumbnail;
