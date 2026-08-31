import { AccessKeyStatus } from '@enums/access-key-status';
import { IsoDateTime } from '@interfaces/common-response';

/**
 * Ключ доступа в списке. Ни хэша, ни самого ключа здесь нет - только его признаки.
 * Поле id одновременно служит идентификатором владельца данных.
 */
export interface AccessKey {
  id: string;
  description: string;
  status: AccessKeyStatus;
  createdAt: IsoDateTime;
}

/**
 * Только что созданный ключ. Сырое значение приходит единственный раз:
 * в базе лежит хэш, и повторно его не получить.
 */
export interface CreatedAccessKey {
  id: string;
  key: string;
  description: string;
}
