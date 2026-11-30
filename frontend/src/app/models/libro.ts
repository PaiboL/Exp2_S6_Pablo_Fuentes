export interface Libro { id: number; titulo: string; autor: string; anioPublicacion: number; genero: string; }
export type LibroInput = Omit<Libro, 'id'>;
