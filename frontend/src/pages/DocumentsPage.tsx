import { useState, useCallback } from "react";
import { useParams } from "react-router-dom";
import { DocumentIcon } from "@heroicons/react/24/outline";
import { PageHeader, EmptyState, PageLoader, ConfirmDialog } from "@/components";
import { useDocuments, useUploadDocument, useDeleteDocument, useDownloadDocument } from "@/hooks";
import { UploadDropzone } from "@/components/UploadDropzone";
import { DocumentCard } from "@/components/DocumentCard";
import type { DocumentResponse } from "@/types";

export function DocumentsPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const { data: documents, isLoading } = useDocuments(projectId);
  const uploadDoc = useUploadDocument(projectId!);
  const deleteDoc = useDeleteDocument(projectId!);
  const downloadDoc = useDownloadDocument();

  const [uploadProgress, setUploadProgress] = useState<number | null>(null);
  const [uploadError, setUploadError] = useState<string | null>(null);
  const [uploadSuccess, setUploadSuccess] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<DocumentResponse | null>(null);

  const handleUpload = useCallback((file: File) => {
    setUploadError(null);
    setUploadSuccess(false);
    setUploadProgress(0);

    uploadDoc.mutate(
      { file, onProgress: (pct) => setUploadProgress(pct) },
      {
        onSuccess: () => {
          setUploadProgress(null);
          setUploadSuccess(true);
          setTimeout(() => setUploadSuccess(false), 3000);
        },
        onError: (err: unknown) => {
          setUploadProgress(null);
          const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message || "Upload failed";
          setUploadError(msg);
        },
      },
    );
  }, [uploadDoc]);

  const handleDelete = async () => {
    if (!deleteTarget || !projectId) return;
    await deleteDoc.mutateAsync(deleteTarget.id);
    setDeleteTarget(null);
  };

  const handleDownload = (doc: DocumentResponse) => {
    if (!projectId) return;
    downloadDoc.mutate({ projectId, documentId: doc.id, filename: doc.originalFilename });
  };

  if (isLoading) {
    return <PageLoader text="Loading documents..." />;
  }

  return (
    <div>
      <PageHeader
        title="Documents"
        description="Upload and manage project documents."
      />

      <div className="mb-6">
        <UploadDropzone
          onUpload={handleUpload}
          uploading={uploadDoc.isPending}
          progress={uploadProgress ?? undefined}
          error={uploadError}
          success={uploadSuccess}
        />
      </div>

      {(!documents || documents.length === 0) && !uploadDoc.isPending ? (
        <div>
          <EmptyState
            icon={<DocumentIcon className="h-12 w-12" />}
            title="No documents uploaded"
            description="Upload an SRS document to get started with the architecture pipeline."
          />
        </div>
      ) : (
        <div className="space-y-3">
          {documents?.map((doc) => (
            <DocumentCard
              key={doc.id}
              document={doc}
              onDownload={() => handleDownload(doc)}
              onDelete={() => setDeleteTarget(doc)}
            />
          ))}
        </div>
      )}

      <ConfirmDialog
        open={!!deleteTarget}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
        title="Delete Document"
        message={`Are you sure you want to delete "${deleteTarget?.originalFilename}"? This will remove all versions. This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteDoc.isPending}
      />
    </div>
  );
}
