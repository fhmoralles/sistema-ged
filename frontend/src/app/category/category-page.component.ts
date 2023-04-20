import { Component, OnInit } from '@angular/core';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CategoryDTO, CategoryFilter, CategoryService, CategoryType } from './category.service';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { SelectionModel } from '@angular/cdk/collections';
import { FlatTreeControl } from '@angular/cdk/tree';
import { NzTreeFlatDataSource, NzTreeFlattener } from 'ng-zorro-antd/tree-view';
import { NzModalService } from 'ng-zorro-antd/modal';
import { ServiceError } from '../shared/services/api.service';

interface FlatNode {
  expandable: boolean;
  id: number;
  name: string;
  level: number;
  disabled: boolean;
}

@Component({
  selector: 'app-category-page',
  templateUrl: './category-page.component.html',
  styleUrls: ['./category.component.scss']
})
export class CategoryPageComponent extends CheckPermissoesPageComponent implements OnInit {

  search: string;

  type: string;

  types = [
    { label: 'Acervo', value: CategoryType.COLLECTION },
    { label: 'Biblioteca', value: CategoryType.LIBRARY }
  ];

  loading = false;
  private transformer = (node: CategoryDTO, level: number): FlatNode => ({
    expandable: !!node.children && node.children.length > 0,
    name: node.name,
    id: node.id,
    level,
    disabled: false
  });
  selectListSelection = new SelectionModel<FlatNode>(true);

  treeControl = new FlatTreeControl<FlatNode>(
    node => node.level,
    node => node.expandable
  );

  treeFlattener = new NzTreeFlattener(
    this.transformer,
    node => node.level,
    node => node.expandable,
    node => node.children
  );

  dataSource = new NzTreeFlatDataSource(this.treeControl, this.treeFlattener);

  hasChild = (_: number, node: FlatNode): boolean => node.expandable;

  categorySelected: FlatNode | null = null;

  canEmitRowClick = true;

  constructor(
    private categoryService: CategoryService,
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    private modal: NzModalService
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.list();
  }


  list() {
    
    this.loading = true;
    this.categoryService.listFirstLevel({})
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.filterTreeCategories(categories);  
        },
        () => {
          this.loading = false;
        }
      );
  }

  filterTreeCategories(data: CategoryDTO[]) {
    const needsToExpanded = new Set<CategoryDTO>();
    const _filter = (node: CategoryDTO, result: CategoryDTO[]): CategoryDTO[] => {
      console.log('node')
      console.log(node)
      console.log('this.search');
      console.log(this.search);
      console.log('this.type');
      console.log(this.type);

      if (node.name.search(this.search) !== -1 && node.type === (this.type ? this.type : node.type)) {
        result.push(node);
        return result;
      }
      if (Array.isArray(node.children)) {
        const nodes = node.children.reduce((a, b) => _filter(b, a), [] as CategoryDTO[]);
        if (nodes.length) {
          const parentNode = { ...node, children: nodes };
          needsToExpanded.add(parentNode);
          result.push(parentNode);
        }
      }
      return result;
    };
    
    const treeCategories = data.reduce((a, b) => _filter(b, a), [] as CategoryDTO[]);

    this.dataSource.setData(treeCategories);
    //this.treeControl.expandAll();
    this.selectListSelection.clear();
    this.categorySelected = null;
    this.loading = false;
  }

  selectCategoria(node: FlatNode) {
    this.selectListSelection.clear();

    if (this.categorySelected?.id !== node.id) {
      this.selectListSelection.toggle(node);
      this.categorySelected = node;
    } else {
      this.categorySelected = null;
    }

  }


  create() {
    if (this.categorySelected) {
      this.router.navigate(['category', 'new', this.categorySelected?.id]);
    } else {
      this.router.navigate(['category', 'new']);
    }
  }

  edit(categoryId: number) {
    this.router.navigate(['category', categoryId]);
  }

  delete(category: FlatNode) {
    this.modal.confirm({
      nzTitle: 'Remover registro',
      nzContent: `
        <strong>Atenção</strong>: Tem certeza que deseja excluir a categoria: ` + category.name + `?
        <br> <strong>Essa ação não pode ser desfeita.</strong>
        `,
      nzOnOk: () => this.doDelete(category.id),
      nzOnCancel: () => this.canEmitRowClick = true,
      nzOkText: 'Confirmar',
    });
  }

  doDelete(categoryId: number) {
    this.canEmitRowClick = true;
    return this.deleteFn(categoryId)
      .toPromise()
      .then(() => {
        this.message.success('Registro removido com sucesso');
        this.list();
      })
      .catch((e: ServiceError) => {
        this.message.error(e.message);
      });
  }

  deleteFn = (categoryId: number | 0) => this.categoryService.delete(categoryId);

  formatItemFn = (category: CategoryDTO) => `Usuário ${category.name}`;

  resetFilter() {
    this.search = '';
    this.type = '';
    this.list();
  }

}
