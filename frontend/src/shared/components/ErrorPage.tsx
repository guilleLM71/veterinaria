import { useRouteError, isRouteErrorResponse, useNavigate } from 'react-router-dom';
import { Button } from '@/shared/ui/Button';
import { ArrowLeft } from 'lucide-react';

export function ErrorPage() {
  const error = useRouteError();
  const navigate = useNavigate();

  let title = 'Error inesperado';
  let message = 'Ocurrió un error al cargar esta página.';

  if (isRouteErrorResponse(error)) {
    if (error.status === 404) {
      title = 'Página no encontrada';
      message = 'La página que buscas no existe o la ruta es incorrecta.';
    } else {
      title = `${error.status} ${error.statusText}`;
    }
  }

  return (
    <div className="flex items-center justify-center h-full">
      <div className="text-center space-y-4">
        <h1 className="text-4xl font-bold text-gray-900">{title}</h1>
        <p className="text-gray-500">{message}</p>
        <Button onClick={() => navigate('/dashboard')} className="flex items-center gap-2 mx-auto">
          <ArrowLeft className="w-4 h-4" />
          Volver al inicio
        </Button>
      </div>
    </div>
  );
}
