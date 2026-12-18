import { OccupancyBed } from "../../../types";
import { Button, Pill } from "../../../components/ui";
import { Avatar } from "../../../components/ui";
import { occupancyEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { BED_LABEL } from "../../../utils/occupancy";
import { formatDate, money } from "../../../utils/format";

interface Props { bed: OccupancyBed; onChanged: () => void }

export function BedRow({ bed, onChanged }: Props) {
    const moveIn = useMutation(occupancyEndpoints.moveIn, "Move-in confirmed");
    const moveOut = useMutation(occupancyEndpoints.moveOut, "Move-out confirmed");

    const confirmIn = async () => (await moveIn.run(bed._id)) && onChanged();
    const confirmOut = async () => {
        if (await moveOut.run(bed._id)) {
            onChanged();
        }
    };

    return (
        <div className="card flex justify-between items-center flex-wrap gap-2">
            <div className="flex items-center gap-3 min-w-0">
                {bed.tenant && <Avatar name={bed.tenant.fullName} image={bed.tenant.image} size={36} />}
                <div className="min-w-0">
                    <b>Bed {bed.label}</b>{bed.tenant && <span> • {bed.tenant.fullName}</span>}
                    <div className="text-sm text-slate-500">
                        {money(bed.price)}/mo{bed.booking && ` • ${bed.booking.code} • from ${formatDate(bed.booking.moveInDate)} (${bed.booking.durationMonths} mo)`}
                    </div>
                </div>
            </div>
            <div className="flex items-center gap-2 flex-wrap">
                <Pill status={bed.status} label={BED_LABEL[bed.status]} />
                {bed.status === "pending" && <Button loading={moveIn.loading} onClick={confirmIn}>Confirm Move-In</Button>}
                {bed.status === "occupied" && <Button variant="secondary" loading={moveOut.loading} onClick={confirmOut}>Confirm Move-Out</Button>}
            </div>
        </div>
    );
}
