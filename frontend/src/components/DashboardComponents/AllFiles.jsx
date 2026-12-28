import api from "../../api/axiosConfig";
import { useState, useEffect } from "react";
import { useSearchParams } from "react-router-dom";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { useTranslation } from "react-i18next";
import File from "./File";
import FileViewPage from "./FileViewPage";
import LoadingBar from "../loading/LoadingBar";

const PAGE_SIZE = 20;

const Pagination = ({ page, totalPages, totalElements, onChange }) => {
  const { t } = useTranslation();
  if (totalPages <= 1) return null;

  const buttonClass =
    "flex items-center gap-1 px-3 py-2 text-sm font-semibold text-slate-600 bg-white border border-slate-200 rounded-xl hover:bg-slate-50 hover:border-blue-200 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:bg-white disabled:hover:border-slate-200 transition-colors";

  return (
    <div className="flex items-center justify-between mt-6">
      <span className="text-xs text-slate-400">
        {t("filesTotal", { count: totalElements })}
      </span>
      <div className="flex items-center gap-3">
        <button
          className={buttonClass}
          disabled={page === 0}
          onClick={() => onChange(page - 1)}
        >
          <ChevronLeft size={16} /> {t("previous")}
        </button>
        <span className="text-sm text-slate-500">
          {t("pageOf", { page: page + 1, total: totalPages })}
        </span>
        <button
          className={buttonClass}
          disabled={page + 1 >= totalPages}
          onClick={() => onChange(page + 1)}
        >
          {t("next")} <ChevronRight size={16} />
        </button>
      </div>
    </div>
  );
};

const AllFiles = () => {
  const [data, setData] = useState([]);
  const [pageInfo, setPageInfo] = useState({ totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [selectedId, setSelectedId] = useState(null);
  const [searchParams, setSearchParams] = useSearchParams();
  const { t } = useTranslation();

  // The URL shows pages starting at 1, the backend counts from 0
  const page = Math.max((parseInt(searchParams.get("page"), 10) || 1) - 1, 0);

  const goToPage = (newPage) => {
    setSearchParams(newPage === 0 ? {} : { page: String(newPage + 1) });
  };

  useEffect(() => {
    const fetchFiles = async () => {
      setLoading(true);
      try {
        const response = await api.get("files", {
          params: { page, size: PAGE_SIZE },
        });
        const { content, page: info } = response.data;

        // The page in the URL is past the end (e.g. files were deleted): jump to the last page
        if (content.length === 0 && info.totalPages > 0 && page >= info.totalPages) {
          setSearchParams(
            info.totalPages === 1 ? {} : { page: String(info.totalPages) },
            { replace: true }
          );
          return;
        }

        setData(content);
        setPageInfo({ totalPages: info.totalPages, totalElements: info.totalElements });
      } catch (err) {
        console.error("Failed to fetch files:", err);
      } finally {
        setLoading(false);
      }
    };
    fetchFiles();
  }, [page, setSearchParams]);

  useEffect(() => {
    document.title = `File Storage App - ${t('allFiles')}`
  }, [t]);

  if (loading) return <LoadingBar />

  return (
    <div className="p-6">
      {data && data.length > 0 ? (
        <>
          <div className="grid grid-cols-1 gap-2">
            {data.map((file) => (
              <File
                key={file.uuid}
                uuid={file.uuid}
                originalFilename={file.originalFilename}
                size={file.size}
                filetype={file.filetype}
                isDeleted={file.isDeleted}
                onClick={(uuid) => setSelectedId(uuid)}
              />
            ))}
          </div>
          <Pagination
            page={page}
            totalPages={pageInfo.totalPages}
            totalElements={pageInfo.totalElements}
            onChange={goToPage}
          />
        </>
      ) : (
        <div className="text-center py-20 bg-slate-50 rounded-2xl border-2 border-dashed border-slate-200">
          <p className="text-slate-400 font-medium">{t("noFilesFound")}</p>
        </div>
      )}
      {selectedId && (
        <FileViewPage
          uuid={selectedId}
          onClose={() => setSelectedId(null)}
        />
      )}
    </div>
  );
}

export default AllFiles;
