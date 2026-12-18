// the success envelope that responseFormatter sends: {message:true, status, data, extra}
export interface ApiSuccess<T> {
    message: true;
    status: number;
    data: T;
    extra?: string;
}

// the failure envelope of globalError: {message:false, status, err_message, cause?}
export interface ApiFailure {
    message: false;
    status: number;
    err_message: string;
    cause?: unknown;
}

export interface DataInfo {
    count: number;
    totalPages: number;
    page: number;
    limit: number;
}

export interface Paginated<T> {
    dataInfo: DataInfo;
    data: T[];
}
