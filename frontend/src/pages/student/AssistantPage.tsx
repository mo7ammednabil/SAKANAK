import { PageHeader } from "../../components/shared/PageHeader";
import { AssistantPanel } from "../../features/assistant/components/AssistantPanel";
import { useT } from "../../store/LangContext";

export function AssistantPage() {
    const { t } = useT();
    return (
        <div className="space-y-4">
            <PageHeader title={t("Assistant")} />
            <AssistantPanel />
        </div>
    );
}
