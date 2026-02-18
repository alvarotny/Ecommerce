export interface Category {
  id: string
  parentId: string | null
  name: string
  slug: string
  description: string | null
  displayOrder: number
  active: boolean
}

export interface CategoryTree extends Category {
  children: CategoryTree[]
}
