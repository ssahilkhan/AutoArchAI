import { useParams } from "react-router-dom";
import { PageHeader, Card, CardTitle, StatusBadge } from "@/components";

const stages = ["Documents", "Requirements", "Decisions", "Model", "Technology", "Validation", "Quality"];

export function ProjectDetailPage() {
  const { projectId } = useParams();
  return (
    <div>
      <PageHeader title="Project Overview" description={`Project ${projectId?.slice(0, 8)}...`} />
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardTitle>Pipeline Progress</CardTitle>
          <div className="mt-4 space-y-3">
            {stages.map((s, i) => (
              <div key={s} className="flex items-center gap-3">
                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-gray-800 text-xs text-gray-400">{i + 1}</span>
                <span className="flex-1 text-sm text-gray-300">{s}</span>
                <StatusBadge variant="neutral">Pending</StatusBadge>
              </div>
            ))}
          </div>
        </Card>
        <Card>
          <CardTitle>Quick Stats</CardTitle>
          <div className="mt-4 space-y-4">
            {[
              ["Documents", "0"],
              ["Requirements", "0"],
              ["Decisions", "0"],
              ["Findings", "0"],
            ].map(([l, v]) => (
              <div key={l} className="flex justify-between text-sm">
                <span className="text-gray-400">{l}</span>
                <span className="font-medium text-gray-200">{v}</span>
              </div>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
