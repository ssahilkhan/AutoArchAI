import { useState, useEffect } from "react";
import { Modal, Button } from "@/components";
import { useUpdateProject } from "@/hooks";
import type { ProjectResponse } from "@/types";

interface Props {
  open: boolean;
  onClose: () => void;
  project: ProjectResponse;
}

export function EditProjectModal({ open, onClose, project }: Props) {
  const updateProject = useUpdateProject();
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    if (open && project) {
      setName(project.projectName);
      setDescription(project.projectDescription ?? "");
      setError("");
    }
  }, [open, project]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");

    if (name.trim().length < 3) {
      setError("Project name must be at least 3 characters");
      return;
    }

    try {
      await updateProject.mutateAsync({
        id: project.id,
        data: {
          projectName: name.trim(),
          projectDescription: description.trim() || undefined,
        },
      });
      onClose();
    } catch (err: any) {
      setError(err.response?.data?.message || "Failed to update project");
    }
  };

  return (
    <Modal open={open} onClose={onClose} title="Edit Project">
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="rounded-lg bg-red-500/10 p-3 text-sm text-red-400">{error}</div>
        )}
        <div>
          <label className="mb-1 block text-sm font-medium text-muted-foreground">Project Name *</label>
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="w-full rounded-lg border border-border bg-muted px-3 py-2 text-sm text-foreground placeholder-muted-foreground/50 focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
            autoFocus
          />
        </div>
        <div>
          <label className="mb-1 block text-sm font-medium text-muted-foreground">Description</label>
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={3}
            className="w-full rounded-lg border border-border bg-muted px-3 py-2 text-sm text-foreground placeholder-muted-foreground/50 focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
          />
        </div>
        <div className="flex justify-end gap-2">
          <Button type="button" variant="secondary" onClick={onClose}>Cancel</Button>
          <Button type="submit" loading={updateProject.isPending}>Save Changes</Button>
        </div>
      </form>
    </Modal>
  );
}
