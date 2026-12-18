import { CreateGroupForm } from "../../features/community/components/CreateGroupForm";
import { PageHeader } from "../../components/shared/PageHeader";
export const CreateGroupPage = () => (
    <div className="space-y-4">
        <PageHeader title="Create Group" />
        <CreateGroupForm />
    </div>
);
