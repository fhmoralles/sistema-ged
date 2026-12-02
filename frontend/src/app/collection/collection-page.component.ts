import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CheckPermissoesPageComponent } from '../shared/utils/check-permissoes-page-component.service';
import { Location } from '@angular/common';
import { AuthService } from '../auth/auth.service'; import { CategoryDTO, CategoryFilter, CategoryService } from '../category/category.service';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { DocumentBasicDTO, DocumentCategoryFilter, DocumentFileParams, DocumentFilter, DocumentFullDTO, DocumentService } from '../document/document.service';
import { Type, UserService } from '../user/user.service';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { ClientService } from '../client/client.service';
import { DirectLinkDTO, DirectLinkService } from '../direct-link/direct-link.service';
import { NzModalService } from 'ng-zorro-antd/modal';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ServiceError } from '../shared/services/api.service';
import { isFormInvalid } from '../shared/utils/form-utils';

@Component({
  selector: 'app-collection-page',
  templateUrl: './collection-page.component.html',
  styleUrls: ['./collection.component.scss']
})
export class CollectionPageComponent extends CheckPermissoesPageComponent implements OnInit {

  categories: CategoryDTO[] = [];
  directoryCategories: CategoryDTO[] = [];
  categorySelected: CategoryDTO | null = null;

  documents: DocumentBasicDTO[] | null = null;
  documentsFiltered: DocumentBasicDTO[] = [];
  search: string;
  pageIndexDocument = 1;
  pageSizeDocument = 10;
  pageTotalDocument = 20;
  documentSelect: DocumentFullDTO | null = null;

  loading = false;
  loadingZip = false;
  loadingLink = false;

  clients: any[] = [];
  clientId: number = -1;
  
  usersSelect: any[] = [];
  userFilter: number;

  isVisibleLogin = false;
  formLogin: UntypedFormGroup;
  passwordVisibleLogin = false;

  constructor(
    protected message: NzMessageService,
    protected router: Router,
    protected location: Location,
    protected authService: AuthService,
    private categoryService: CategoryService,
    private documentService: DocumentService,
    public route: ActivatedRoute,
    private clientService: ClientService,
    private userService: UserService,
    private fb: UntypedFormBuilder,
  ) {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();

    var documentId = null;
    this.route.params.subscribe(params => {
      documentId = params['documentId'];
    });

    if (documentId != null && documentId != "") {

      this.formLogin = this.fb.group({
        login: [null, [Validators.required, Validators.email]],
        password: [null, [Validators.required]],
        library: [null, []],
        document: [null, []],
      });
  
      this.openDocumentLink(documentId);
    } else {
      this.searchClients();
      //this.searchUsers();
    }
  }

  listCategories() {
    this.loading = true;
    this.categoryService.listCollectionFirstLevel(this.clientId || -1)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;

          this.directoryCategories = [];
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  searchClients() {
    this.clientService.listActive({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          this.clients = clients.map(client => ({ label: client.socialName, value: client.id }));
          this.listCategories();
        },
        () => {

        }
      );
  }

  backToInitialCategories() {
    this.categories = [];
    this.directoryCategories = [];
    this.categorySelected = null;
    this.documents = null;
    this.documentsFiltered = [];
    this.search = '';
    this.documentSelect = null;
    this.listCategories();
  }

  openCategory(category: CategoryDTO, clearSelectDocument: Boolean = true) {

    this.search = '';
    this.loading = true;    
    this.categoryService.listCollectionChildren(category.id, this.clientId || -1)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;
          this.categorySelected = category;

          let indexCategory = this.directoryCategories.indexOf(category);

          while (indexCategory >= 0) {
            this.directoryCategories.splice(indexCategory, 1);
            if (!this.directoryCategories[indexCategory]) {
              indexCategory = -1;
            }
          }

          this.directoryCategories.push(category);
          this.listDocuments(clearSelectDocument);
        },
        () => {
          this.loading = false;
        }
      );
  }

  formatItemFnDocument = (document: DocumentFullDTO) => `Documento ${document.name}`;

  pageIndexChangeDocument(pageIndex: number) {
    this.pageIndexDocument = pageIndex;
    this.listDocuments();
  }

  pageSizeChangeDocument(pageSize: number) {
    this.pageSizeDocument = pageSize;
    this.pageIndexChangeDocument(1);
  }

  listDocuments(clearSelectDocument: Boolean = true) {

    this.documents = null;
    this.documentsFiltered = [];
    if (clearSelectDocument) {
      this.documentSelect = null;
    }
    if (this.categorySelected) {

      var clientsIdFilter: number[] | undefined = [];
      //var onlyWithoutClientFilter = null;
      if (this.clientId && this.clientId > 0) {
        clientsIdFilter[0] = this.clientId;
      } else if (this.authService.currentUser?.type == Type.ADMIN) {
        clientsIdFilter = this.clients.map(client => client.value);
      } else {
        clientsIdFilter = this.authService.currentUser?.clientsId;        
      }

      const filters: DocumentCategoryFilter = {
        categoryId: this.categorySelected?.id,
        onlyWithoutClient: false,
        clientsId: clientsIdFilter?.length == 0 ? undefined : clientsIdFilter,
      };

      this.loading = true;
      this.documentService.listCategory(filters)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (documents) => {
            this.documents = documents;
            this.filterDocuments();
            this.loading = false;
          },
          () => {
            this.loading = false;
          }
        );
    }
  }

  filterDocuments() {
    const term = (this.search || '').trim().toLowerCase();
    const source = this.documents || [];
    this.pageIndexDocument = 1;

    if (!term) {
      this.documentsFiltered = source;
      return;
    }

    this.documentsFiltered = source.filter((document) => {
      const name = (document?.name || '').toLowerCase();
      const client = (document?.client?.socialName || '').toLowerCase();
      return name.includes(term) || client.includes(term);
    });
  }

  openDocument(documentId: number) {
    this.loading = true;
    this.documentService.get(documentId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (document) => {
          this.loading = false;
          this.documentSelect = document;
          this.searchUsers();
        },
        (e) => {
          this.loading = false;
          this.message.error(e.message);
        }
      );
  }

  openDocumentLink(documentId: number) {
    this.loading = true;
    this.documents = null

    this.documentService.get(documentId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (document) => {
          this.loading = false;
          if (this.authService.currentUser?.type === Type.ADMIN ||
            this.authService.currentUser?.clientsId?.includes(document.client.id)) {
            this.createDirCategory(document.category);
            this.openCategory(document.category, false);
            this.documentSelect = document;
            this.isVisibleLogin = true;
          } else {
            this.message.error('Documento não pode ser acessado por esse usuário!');
            this.router.navigate(['collection']);
          }
        },
        (e) => {
          this.loading = false;
          this.message.error(e.message);
        }
      );
  }

  createDirCategory(category: CategoryDTO) {
    if (category.categoryHierarchy) {
      this.directoryCategories.push(category.categoryHierarchy);
      this.createDirCategory(category.categoryHierarchy);
    }

    this.directoryCategories.sort((a, b) => {
      return a.categoryHierarchy ? a.categoryHierarchy.id != b.id
        ? -1 : 1 : -1
    })
  }

  get clientsUser() {
    return this.authService.currentUser?.clientsId || []
  }

  countDocuments(documents: DocumentFullDTO[]) {
    if (documents) {
      if (this.clientsUser.length > 0) {
        return documents.filter(d =>
          this.clientsUser?.includes(d.client?.id)).length;
      } else {
        return documents.filter(d => d.client).length;
      }
    } else {
      return 0;
    }
  }

  downloadAll(documentSelect: DocumentFullDTO) {
    this.loadingZip = true;
    this.documentService.zipFile(documentSelect.id)
      .pipe()
      .subscribe(
        (response) => {
          const blob = new Blob([response], { type: 'application/zip, application/octet-stream' });
          const url = window.URL.createObjectURL(blob);

          Object.assign(document.createElement('a'), {
            target: '_blank',
            download: 'document_' + documentSelect.id + '.zip',
            href: url,
          }).click();
          this.loadingZip = false;

          documentSelect.files.forEach(documentFile => {
            this.createClickFile(documentFile.id);
          });
        },
        (e) => {
          this.loadingZip = false;
          this.message.error('Não foi possível gerar o arquivo para donwload!');
        });
  }

  gerarLinkAcesso(documentSelect: DocumentFullDTO) {

    if (!this.userFilter) {
      this.message.info("Selecione um usuário para gerar o link!");
      return;
    }

    this.loadingLink = true;
    this.categoryService.generateLink({ documentId: documentSelect.id, 
        userId: this.userFilter ? this.userFilter : -1 })
      .pipe()
      .subscribe(
        (response) => {
          this.loadingLink = false;
          console.log(response);
          /*
          this.modal.info({
              nzTitle: 'Link gerado com sucesso!',
              nzContent: '<a href="' + response.link + '">Link</></p>',
              nzOnOk: () => console.log('Info OK')
          });
          */
          navigator.clipboard.writeText(response?.link || '')
          .then(() => {
            this.message.success('Link copiado com sucesso!');
          })
          .catch((err) => {
            this.message.success('Erro ao copiar Link ' + err);
          });
               
        },
        (e) => {
          this.loadingLink = false;
          this.message.error('Não foi possível gerar o link para donwload!');
        });
  }

  createClickFile(documentFileId: number) {
    this.documentService.createClickFile(documentFileId)
      .pipe()
      .subscribe(
        () => {
          this.openDocument(this.documentSelect?.id || -1);
        },
        (e) => { });
  }

  filterCollectionClient() {
    this.listCategories();
  }

  get disallowDownload() {
    return this.authService.currentUser?.disallowDownload;
  }

  get isAdmin() {
    return this.authService.isAdmin;
  }

  searchUsers() {
    this.userService.list({ userType: Type.CLIENT, clientId: this.documentSelect?.client.id })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (users) => {
          this.usersSelect = users.map(user => ({ label: user.name, value: user.id }));
        },
        () => {

        }
      );
  }

  handleCancel() {
    this.authService.logout();
    this.router.navigate(['login']);
  }

  handleOk() {

    if (isFormInvalid(this.formLogin)) {
      this.message.warning("Preencha dos dados de confirmação de acesso!")
      return;
    }

    this.authService.loginDirectLink(this.formLogin.value)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (user) => {
          if (user.id !== this.authService.currentUser?.id) {
            this.message.error("Loing inválido para acesso!!!");
            this.handleCancel();
            //this.authService.logout();
            //this.router.navigate(['/logout']);
          } else {
            this.isVisibleLogin = false;
          }
        },
        (error: ServiceError) => {
          this.message.error(error.message);
          this.authService.logout();
        }
      );
  }

}
