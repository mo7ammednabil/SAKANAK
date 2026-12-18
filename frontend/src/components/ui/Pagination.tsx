import { DataInfo } from "../../types";
import { Button } from "./Button";

// the backend sends dataInfo {count,totalPages,page,limit}
export function Pagination({ info, onPage }: { info: DataInfo | undefined; onPage: (page: number) => void }) {
    if (!info || info.totalPages <= 1) return null;
    return (
        <div className="flex items-center justify-center gap-3 pt-2">
            <Button variant="secondary" disabled={info.page <= 1} onClick={() => onPage(info.page - 1)}>Prev</Button>
            <span className="text-sm text-slate-600">{info.page} / {info.totalPages}</span>
            <Button variant="secondary" disabled={info.page >= info.totalPages} onClick={() => onPage(info.page + 1)}>Next</Button>
        </div>
    );
}
