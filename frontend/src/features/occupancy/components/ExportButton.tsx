import { Download } from "lucide-react";
import { Button } from "../../../components/ui";
import { occupancyEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { downloadBlob } from "../../../utils/download";

export function ExportButton({ propertyId }: { propertyId: string }) {
    const { run, loading } = useMutation(occupancyEndpoints.exportCsv);
    const download = async () => {
        const result = await run(propertyId);
        if (result) downloadBlob(result.blob, result.fileName ?? `roster-${propertyId}.csv`);
    };
    return <Button variant="secondary" loading={loading} onClick={download}><Download size={16} /> Export CSV</Button>;
}
