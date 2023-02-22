import { Component, OnInit, Input, Output, EventEmitter, OnChanges, SimpleChange, SimpleChanges, TemplateRef } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { ServiceError } from 'src/app/shared/services/api.service';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { OnDestroyMixin, untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { AuthService } from '../../auth/auth.service';

export interface PaginationFilter {
  pageIndex?: number;
  pageSize?: number;
  pageTotal?: number;
}

export interface PaginationDTO {
  pageIndex: number;
  pageSize: number;
  pageTotal: number;
  rows: [];
}

@Component({
  selector: 'app-crud-table',
  templateUrl: './crud-table.component.html',
  styleUrls: ['./crud-table.component.scss']
})
export class CrudTableComponent<T> extends OnDestroyMixin implements OnInit, OnChanges {

  @Input() resourceSingular: string;
  @Input() resourcePlural: string;

  @Input() showHeader = true;

  @Input() showSearch = true;
  @Input() searchInputPlaceholder = '';

  @Input() showPagination = true;
  @Input() frontPagination = true;
  @Input() showNzPagination  = true;

  @Input() showActions = true;

  @Input() fields: any[];
  @Input() items: Observable<T[]> | T[];

  @Input() showEditBtn = true;
  @Input() editBtnText: string | null = null;
  @Input() editBtnType = 'default';
  @Input() showEditBtnIcon = true;

  @Input() showDeleteBtn = true;
  @Input() deleteBtnText: string | null = null;
  @Input() deleteBtnType = 'default';
  @Input() showDeleteBtnIcon = true;

  @Input() showViewBtn = false;
  @Input() viewBtnText: string | null = null;
  @Input() viewBtnType = 'default';
  @Input() showViewBtnIcon = true;

  @Input() showFilters = true;
  @Input() deleteFn: (record: T) => Observable<T>;
  @Input() formatItemFn: (record: T) => string;
  @Input() filters: TemplateRef<void>;
  @Input() extraFilters: TemplateRef<void>;
  @Input() extraActions: TemplateRef<void>;

  @Output() list = new EventEmitter();
  @Output() create = new EventEmitter();
  @Output() edit = new EventEmitter();
  @Output() view = new EventEmitter();
  @Output() searchChange = new EventEmitter();

  @Output() rowClick = new EventEmitter();
  canEmitRowClick = true;

  expandSet = new Set<number>();

  _items: T[] = [];

  @Input() loading = false;
  @Input() pageIndex = 1;
  // @Input() pageSize = 10;
  @Input() pageTotal = 10;
  @Output() pageIndexChange = new EventEmitter();
  @Output() pageSizeChange = new EventEmitter();

  searchTextChanged$: Subject<string> = new Subject<string>();

  private _search: string;
  get search() {
    return this._search;
  }
  set search(value) {
    this.searchTextChanged$.next(value);
    this.searchChange.emit(value);
    this._search = value;
  }

  @Input() hideEditFn: (record: T) => boolean = (_record) => false;
  @Input() hideDeleteFn: (record: T) => boolean = (_record) => false;
  @Input() hideViewFn: (record: T) => boolean = (_record) => false;

  constructor(
    private message: NzMessageService,
    private modal: NzModalService,
    private authService: AuthService
  ) {
    super();
  }

  ngOnInit(): void {
    this.searchTextChanged$
      .pipe(
        debounceTime(350),
        distinctUntilChanged(),
      )
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          this.emitList();
        });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes.items) {
      this.handleItemsChange(changes.items);
    }
  }

  handleItemsChange(itemsChange: SimpleChange) {
    const currentValue = itemsChange.currentValue;

    if (currentValue == null) {
      this._items = [];
      return;
    }

    if (Array.isArray(currentValue)) {
      this._items = currentValue;
      return;
    }

    this.loading = true;
    currentValue
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (items: any[]) => {
          this.loading = false;
          this._items = items;
        },
        (e: ServiceError) => {
          this.loading = false;
          this.message.error(e.message);
        }
    );
  }

  emitList() {
    this.list.emit({ search: this.search });
  }

  emitEdit(item: T) {
    this.edit.emit(item);
  }

  emitView(item: T) {
    this.view.emit(item);
  }

  delete(item: T) {
    this.modal.confirm({
      nzTitle: 'Remover registro',
      nzContent: `
        <strong>Atenção</strong>: Tem certeza que deseja excluir o item: ${this.formatItemFn(item)}?
        <br> <strong>Essa ação não pode ser desfeita.</strong>
        `,
      nzOnOk: () => this.doDelete(item),
      nzOnCancel: () => this.canEmitRowClick = true,
      nzOkText: 'Confirmar',
    });
  }

  doDelete(item: T) {
    this.canEmitRowClick = true;
    return this.deleteFn(item)
      .toPromise()
      .then(() => {
        this.message.success('Registro removido com sucesso');
        this.emitList();
      })
      .catch((e: ServiceError) => {
        this.message.error(e.message);
      });
  }

  shouldShowEdit(data: T): boolean {
    const hideOnRow = this.hideEditFn(data);

    if (hideOnRow) {
      return false;
    }

    return this.showEditBtn;
  }

  shouldShowDelete(data: T): boolean {
    const hideOnRow = this.hideDeleteFn(data);

    if (hideOnRow) {
      return false;
    }

    return this.showDeleteBtn;
  }

  shouldShowView(data: T): boolean {
    const hideOnRow = this.hideViewFn(data);

    if (hideOnRow) {
      return false;
    }

    return this.showViewBtn;
  }

  emitPageIndexChange(pageIndex: number) {
    this.pageIndexChange.emit(pageIndex);
  }

  emitPageSizeChange(pageSize: number) {
    this.pageSizeChange.emit(pageSize);
  }

  emitRowClick(data: T) {
    if (this.canEmitRowClick) {
      this.rowClick.emit(data);
    }
  }

}
