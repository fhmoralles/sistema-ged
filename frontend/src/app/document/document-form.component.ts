import { AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { DocumentFullDTO, DocumentService } from './document.service';
import { CheckPermissoesFormComponent } from '../shared/utils/check-permissoes-form-component.service';
import { AuthService } from '../auth/auth.service';
import { Location } from '@angular/common';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { Client, ClientService } from '../client/client.service';
import { CategoryDTO, CategoryFilter, CategorySelectTreeDTO, CategoryService, CategoryType } from '../category/category.service';
import { SysFileDTO, SysFileService } from '../shared/services/sys-file.service';
import { StorageService } from '../shared/services/storage.service';
import { Type } from '../user/user.service';
import { getSignedUrl } from '@aws-sdk/s3-request-presigner';
import { s3Client } from 'src/environments/environment';
import { GetObjectCommand } from '@aws-sdk/client-s3';

@Component({
  selector: 'app-document-form',
  templateUrl: './document-form.component.html',
  styleUrls: ['./document.component.scss']
})
export class DocumentFormComponent extends CheckPermissoesFormComponent implements OnInit {

  @Input() 
  document: DocumentFullDTO | null = null;

  @Input() 
  clientInput: Client | null = null;
  @Input() 
  clientModal = false;

  companies: any[] = [];
  clients: any[] = [];

  categories: any[] = [];
  categorySelected: any = [];
  fileList: SysFileDTO[] = [];

  fileIndex: number = 0;
  fileLoading: Boolean[] = [];

  pdfPreview = false;
  //videoPreview = false;
  //historyPreview = false;
  imagePreview = false;  

  pdfSrc: Blob;
  imageUrl: string;  
  videoUrl: string;
  //imageUrl: string;
  //documentFilePdf: DocumentFileParams;


  constructor(
    private documentService: DocumentService,
    private fb: FormBuilder,
    protected authService: AuthService,
    protected router: Router,
    protected location: Location,
    private clientService: ClientService,
    private categoryService: CategoryService,
    protected message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private sysFileService: SysFileService,
    private storageService: StorageService
  ) {
    super(message);
  }

  ngOnInit(): void {
    super.ngOnInit();
    if (this.isCreating) {
      this.buildCreateForm();
    } else {
      this.buildEditForm();
    }

    this.searchClients();
    this.listCategories();
    this.categorySelected = undefined;
  }

  searchClients() {
    this.clientService.listActive({ search: '' })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (clients) => {
          /*
          if (this.isTechnical) {
            clients = clients.filter(c => this.authService.currentUser?.clientsId?.includes(c.id));
          }
          */
          this.clients = clients.map(client => ({ label: client.socialName, value: client.id }));
          if (this.clientInput) {
            this.form.controls.clientId.setValue(this.clientInput.id);
            this.form.controls.clientId.enable();
          }
        },
        () => {

        }
      );
  }

  listCategories() {
    const filters: CategoryFilter = {
      search: ""
    };

    this.loading = true;
    this.categoryService.listSelectTree(filters)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (categories) => {
          this.categories = categories;
          console.log(this.clientInput);
          this.categoryService.disableCategoriesWithChildren(
            this.categories);
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  buildCreateForm() {
    console.log('buildCreateForm 01')
    this.form = this.fb.group({
      name: [null, [Validators.required]],
      categoryId: [null, [Validators.required]],
      revision: [null],
      comments: [false],
      clientId: [{ value: null, disabled: true }],
      description: [null],
      notNotifyUpload: [false],
      notNotifySummary: [false]
    });
    console.log('buildCreateForm 02')
  }

  buildEditForm() {
    if (this.document?.files) {
      this.fileList = this.document?.files.map(df => df.file);
    }

    this.form = this.fb.group({
      name: [this.document?.name, [Validators.required]],
      categoryId: [this.document?.category.id, [Validators.required]],
      revision: [this.document?.revision],
      comments: [this.document?.comments],
      clientId: [{ value: this.document?.client?.id, disabled: this.document?.category.type != CategoryType.COLLECTION }],
      description: [this.document?.description],
      notNotifyUpload: [this.document?.notNotifyUpload],
      notNotifySummary: [this.document?.notNotifySummary]
    });

    //
    this.cdr.detectChanges();
  }

  get isCreating() {
    return this.document === null;
  }

  get successMessage() {
    return this.isCreating ? 'Documento criado com sucesso' : 'Documento atualizado com sucesso';
  }

  handleGoBack() {
    this.router.navigate(['document']);
  }

  doSubmit() {

    const params = {
      ...this.form.value,
      sysFilesId: this.fileList.map(f => f.id),
      passwordConfirmation: undefined,
      lastLogin: undefined
    };

    if (this.categorySelected && this.categorySelected.type == CategoryType.COLLECTION && !this.form.value.clientId) {
      console.log("3")
      //this.message.warning('');
      this.loading = false;
      this.message.warning('Necessário selecionar um cliente!');
      throw ('Necessário selecionar um cliente!');
    }

    if (this.isCreating) {
      return this.documentService.create(params);
    } else {
      return this.documentService.update(this.document!.id, params);
    }
  }

  afterSubmitSuccess(document: DocumentFullDTO, continuar: boolean): void {
    if (continuar) {
      if (this.clientInput) {
        this.form.reset();
        console.log('searchClients');
        console.log('listCategories');
        console.log('this.categorySelected');
        this.categorySelected = undefined;
        this.fileList = [];
        this.fileIndex = 0;
        this.fileLoading= [];
      } else {
        this.router.navigate(['document', document.id]);
      }
    } else {
      this.router.navigate(['document']);
    }
  }

  handlePreviousOrNext(documentId: number) {
    this.get(documentId);
    this.router.navigate(['document', documentId]);
  }

  get(documentId: number) {
    this.loading = true;
    this.documentService.get(documentId)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (document) => {
          this.loading = false;
          this.document = document;
          this.buildEditForm();
        },
        (e) => {
          this.loading = false;
          this.router.navigate(['/document']);
          this.message.error(e.message);
        }
      );
  }

  changingSelectCategory() {
    this.loading = true;
    console.log(this.form);
    if (this.form && this.form.value && this.form.value.categoryId) {
      this.categoryService.get(this.form.value.categoryId)
        .pipe(untilComponentDestroyed(this))
        .subscribe(
          (category) => {
            this.loading = false;
            this.categorySelected = category;
            if (category.type != CategoryType.COLLECTION) {
              this.form.controls.clientId.setValue(null);
              this.form.controls.clientId.disable();
            } else {
              this.form.controls.clientId.enable();
              if (this.clientInput) {
                this.form.controls.clientId.setValue(this.clientInput.id);
              }
            }
          },
          (e) => {
            this.loading = false;
            this.router.navigate(['/category']);
            this.message.error(e.message);
          }
        );
    }
  }

  fileImageChange(file: any) {

    this.fileIndex++;
    var indexLocal = this.fileIndex;
    this.fileLoading[indexLocal] = true;

    const sysFileDTO = {
      filePath: 'imagem',
      imageFile: file,
      name: ''
    };

    this.cdr.detectChanges();
    this.sysFileService.create(sysFileDTO)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        sysFile => {
          this.fileLoading[indexLocal] = false;
          this.fileList.push(sysFile);
        },
        (e) => {
          this.fileLoading[indexLocal] = false;
          this.message.error(e.message);
        }
      );
  }

  downLoadFile(file: SysFileDTO) {
    this.storageService.getFile(file.objectKey)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (response) => {
          console.log(response);
          const blob = new Blob([response], { type: 'application/' + file.type });
          const url = window.URL.createObjectURL(blob);

          Object.assign(document.createElement('a'), {
            target: '_blank',
            download: file.name + '.' + file.type,
            href: url,
          }).click();
        });
  }

  deleteFile(sysFile: SysFileDTO) {
    this.fileList = this.fileList.filter(obj => obj !== sysFile);
  }

  isImage(url: any) {
    return url.indexOf('.jpg') >= 0 || url.indexOf('.png') >= 0 || url.indexOf('.PNG') >= 0
      || url.indexOf('.jpeg') >= 0;
  }

  isVideo(url: any) {
    return url.indexOf('.mp4') >= 0;
  }

  isPdf(url: any) {
    return url.indexOf('.pdf') >= 0 || url.indexOf('.PDF') >= 0;
  }

  isDoc(url: any) {
    return url.indexOf('.docx') >= 0 || url.indexOf('.doc') >= 0 || url.indexOf('.odt') >= 0;
  }

  isExcel(url: any) {
    return url.indexOf('.xlsx') >= 0 || url.indexOf('.xls') >= 0;
  }

  isFile(url: any) {
    return !this.isImage(url) && !this.isPdf(url) && !this.isDoc(url) && !this.isExcel(url) && !this.isVideo(url);
  }

  getFileLoading() {
    return this.fileLoading.filter(l => l === true).length > 0;
  }

  get isTechnical() {
    return this.authService.currentUser?.type === Type.TECHNICAL;
  }

  viewFile(file: SysFileDTO) {

    this.loading = true;
    //this.createClickFile(documentFile.id)

    if (file.type === 'mp4' || file.type === 'mov') {
      //this.videoTempLink(documentFile.file.objectKey);
    } else if (file.type === 'jpg' || file.type === 'jpeg' ||
      file.type === 'png' || file.type === 'PNG') {
      this.imageTempLink(file.objectKey);
    } else {
      this.storageService.getFile(file.objectKey)
        .pipe()
        .subscribe(
          (response) => {
            const blob = new Blob([response], { type: 'application/' + file.type });
            const url = window.URL.createObjectURL(blob);

            if (file.type === 'pdf' ||
              file.type === 'PDF') {
              //this.documentFilePdf = documentFile;
              this.openPdfPreview(url);
            }
            this.loading = false;
          },
          (e) => {
            this.loading = false;
          });
    }
  }
  
  public openPdfPreview(res: any) {
    this.pdfPreview = true;
    this.pdfSrc = res;
  }

  imageTempLink(keyToLink: string) {

    const bucketParams = {
      Bucket: 'thinkproject',
      Key: keyToLink // 'video 2.mp4'
    };

    const run = async () => {
      try {
        const url = await getSignedUrl(s3Client, new GetObjectCommand(bucketParams), { expiresIn: 15 * 60 }); // Adjustable expiration.
        //this.videoUrl = url;
        this.imageUrl = url;
        this.loading = false;
        //this.videoPreview = false;
        this.pdfPreview = false;
        //this.imagePreview = true;
        return url;
      } catch (err) {
        this.loading = false;
        return '';
      }
    };

    run();
  }

  public closeImagePreview() {
    this.imagePreview = false;
  }

  get disallowDownload() {
    return this.authService.currentUser?.disallowDownload;
  }

  public closePreview() {
    this.pdfPreview = false;
  }

}
