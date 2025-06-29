import {Component, effect, inject, OnInit} from '@angular/core';
import { ProductComponent } from '../../products/product/product.component';
import {CommonModule} from '@angular/common';
import { OrderService } from '../../services/order.service';
import { RetourService } from '../../services/retour.service';
import {OrderItemDTO, OrderItemService} from "../../services/orderItem.service";
import { FormsModule } from '@angular/forms';
import { Order } from '../../models/order';
import {ProductService} from "../../services/product.service";
import {forkJoin, Observable} from "rxjs";
import { CustomUserService } from "../../services/customUser.service.";


@Component({
    selector: 'app-retouren',
    standalone: true,
    imports: [CommonModule, ProductComponent, FormsModule],
    templateUrl: './retouren.component.html',
    styleUrls: ['./retouren.component.scss']
})
export class RetourenComponent implements OnInit {
    private orderService = inject(OrderService);
    private retourservice = inject(RetourService);
    private orderItemService = inject(OrderItemService);
    private productService = inject(ProductService);
    private customUserService = inject(CustomUserService);
    protected userInfo = this.customUserService.getUserInfo(); // signal<User>
    protected products = this.productService.getProducts();




    selectedOrderId: string | null = null;
    protected orders = this.orderService.getOrders();
    filteredOrders: Order[] = [];
    itemSelections: {
        [orderId: string]: {
            [productId: string]: {
                [index: number]: boolean;
            };
        };
    } = {};

    showReturnForm = false;
    selectedItemsForReturn: {
        orderId: string;
        orderItemId: string;
        quantityIndex: number;
    }[] = [];

    returnForm = {
        ordernummer: '',
        klantNaam: '',
        klantEmail: '',
        productNaam: '',
        reden: '',
        datumRetouraanvraag: new Date().toISOString().split('T')[0],
        datumOntvangst: ''
    };


    constructor() {
        effect(() => {
            const orderList = this.orders();
            const productList = this.products();

            if (orderList.length === 0 || productList.length === 0) {
                return; // prevent processing if data hasn't loaded yet
            }

            this.filteredOrders = orderList
                .filter(order => !order.retour)
                .map(order => {
                    order.orderItems = (order.orderItems || [])
                        .filter(item => typeof item === 'object' && item !== null)
                        .filter(item => !item.retour)
                        .map(item => ({
                            ...item,
                            product: productList.find(p => p.productId === item.productId)
                        }))
                        .filter(item => item.product && !item.product.giftcard);

                    return order;
                });

            if (this.filteredOrders.length > 0) {
                this.initItemSelections(this.filteredOrders);
            }
        });
    }

    ngOnInit() {
        this.returnForm.datumOntvangst = this.addDays(this.returnForm.datumRetouraanvraag, 3);

        const user = this.userInfo();
        if (user?.userId) {
            this.orderService.loadOrdersByUserId(user.userId);
        }

        this.productService.loadProducts?.();
    }


    mapProductsToOrderItems() {
        this.filteredOrders.forEach(order => {
            order.orderItems.forEach(item => {
                item.product = this.products().find(p => p.productId === item.productId);
            });
        });
    }



    loadOrders() {
        const orderList = this.orders();
        console.log('All orders:', orderList);

        this.filteredOrders = orderList.filter(order => !order.retour);

        for (const order of this.filteredOrders) {
            order.orderItems = (order.orderItems || [])
                .filter(item => typeof item === 'object' && item !== null)
                .filter(item => !item.retour);
            console.log('Order ID:', order.orderId, 'Order Items:', order.orderItems);
        }

        if (this.filteredOrders.length > 0) {
            this.initItemSelections(this.filteredOrders);
        }
    }


    initItemSelections(orders: Order[]) {
        for (const order of orders) {
            const orderId = order.orderId.toString();

            if (!this.itemSelections[orderId]) {
                this.itemSelections[orderId] = {};
            }

            for (const item of order.orderItems || []) {
                if (!item.orderItemId) continue; // check orderItemId aanwezig

                const orderItemId = item.orderItemId.toString();

                if (!this.itemSelections[orderId][orderItemId]) {
                    this.itemSelections[orderId][orderItemId] = {};
                }

                for (let i = 0; i < item.quantity; i++) {
                    if (this.itemSelections[orderId][orderItemId][i] === undefined) {
                        this.itemSelections[orderId][orderItemId][i] = false;
                    }
                }

            }
        }
    }

    createRange(n: number): number[] {
        return Array.from({ length: n }, (_, i) => i);
    }

    trackByOrderId(index: number, order: any): number {
        return order.id;
    }

    trackByOrderItemId(index: number, item: any) {
        return item.orderItemId;
    }

    trackByIndex(index: number): number {
        return index;
    }

    onCheckboxChange(orderId: string, orderItemId: string, index: number, value: boolean) {
        if (this.selectedOrderId && this.selectedOrderId !== orderId) {
            this.clearAllSelections();
        }

        if (!this.selectedOrderId && value) {
            this.selectedOrderId = orderId;
        }

        if (!this.itemSelections[orderId]) {
            this.itemSelections[orderId] = {};
        }
        if (!this.itemSelections[orderId][orderItemId]) {
            this.itemSelections[orderId][orderItemId] = {};
        }

        this.itemSelections[orderId][orderItemId][index] = value;

        if (!this.isAnyItemSelected()) {
            this.selectedOrderId = null;
        }
    }

    clearAllSelections() {
        for (const orderId in this.itemSelections) {
            for (const productId in this.itemSelections[orderId]) {
                for (const index in this.itemSelections[orderId][productId]) {
                    this.itemSelections[orderId][productId][index] = false;
                }
            }
        }
        this.selectedOrderId = null;
    }

    isAnyItemSelected(): boolean {
        for (const orderId in this.itemSelections) {
            const products = this.itemSelections[orderId];
            for (const productId in products) {
                const selections = products[productId];
                for (const index in selections) {
                    if (selections[index]) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    handleRetouren() {
        const selectedItems = [];
        console.log('Filtered orders:', this.filteredOrders);

        for (const orderId in this.itemSelections) {
            const orderItems = this.itemSelections[orderId];
            for (const orderItemId in orderItems) {
                const quantities = orderItems[orderItemId];
                for (const indexStr in quantities) {
                    const index = Number(indexStr);
                    if (quantities[index]) {
                        selectedItems.push({ orderId, orderItemId, quantityIndex: index });
                    }
                }
            }
        }

        if (selectedItems.length > 0) {
            this.selectedItemsForReturn = selectedItems;
            this.showReturnForm = true;

            const first = selectedItems[0];
            const order = this.filteredOrders.find(o => o.orderId?.toString() === first.orderId);
            const orderItem = order?.orderItems?.find(item => item.orderItemId.toString() === first.orderItemId);

            console.log('Selected item:', first);
            console.log('Found order:', order);
            console.log('Found orderItem:', orderItem);
            console.log('Product:', orderItem?.product);

            this.returnForm.ordernummer = order?.orderId.toString() || '';
            this.returnForm.productNaam = selectedItems
                .map(selected => {
                    const order = this.filteredOrders.find(o => o.orderId?.toString() === selected.orderId);
                    const item = order?.orderItems?.find(oi => oi.orderItemId.toString() === selected.orderItemId);
                    return item?.product?.name;
                })
                .filter(name => !!name)
                .join(', ');
            this.returnForm.reden = '';
        }
    }


    submitReturnRequest() {
        const selectedItems = this.selectedItemsForReturn;
        if (!selectedItems.length) return;

        const orderId = selectedItems[0]?.orderId;
        const order = this.filteredOrders.find(o => o.orderId?.toString() === orderId);

        if (!order) {
            console.error('Order niet gevonden');
            return;
        }

        const updateRequests: Observable<any>[] = [];

        if (order.orderItems) {
            selectedItems.forEach(selected => {
                const matchedOrderItem = order.orderItems?.find(
                    oi => oi.orderItemId.toString() === selected.orderItemId
                );
                if (matchedOrderItem) {
                    matchedOrderItem.retour = true;

                    const dto: OrderItemDTO = {
                        orderItemId: matchedOrderItem.orderItemId,
                        quantity: matchedOrderItem.quantity,
                        subtotal: matchedOrderItem.subtotal,
                        product_id: matchedOrderItem.productId,
                        order_id: order.orderId,
                        retour: true
                    };
                    updateRequests.push(this.orderItemService.updateOrderItem(matchedOrderItem.orderItemId, dto));
                }
            });
        }

        forkJoin(updateRequests).subscribe({
            next: async () => {
                // ✅ If all items have retour = true, update the order itself
                const allReturned = order.orderItems.every(oi => oi.retour);
                console.log(allReturned);
                if (allReturned) {
                    order.retour = true;

                    try {
                        await this.orderService.updateOrder(order); // <-- call your async updateOrder here
                        console.log('Order marked as retour');
                    } catch (err) {
                        console.error('Fout bij updaten van order:', err);
                    }
                }

                // ✅ Then create retour record
                const retourPayload = {
                    orderId: Number(orderId),
                    name: this.returnForm.klantNaam,
                    email: this.returnForm.klantEmail,
                    description: this.returnForm.reden,
                    dateofRetour: this.returnForm.datumRetouraanvraag,
                    dateofArrival: this.returnForm.datumOntvangst,
                };

                this.retourservice.createRetour(retourPayload).subscribe({
                    next: (res) => {
                        console.log('Retour succesvol aangemaakt:', res);
                        this.showReturnForm = false;
                        this.returnForm = {
                            ordernummer: '',
                            klantNaam: '',
                            klantEmail: '',
                            productNaam: '',
                            reden: '',
                            datumRetouraanvraag: new Date().toISOString().split('T')[0],
                            datumOntvangst: this.addDays(new Date().toISOString().split('T')[0], 3),
                        };
                        this.loadOrders()
                    },
                    error: (err) => {
                        console.error('Fout bij aanmaken retour:', err);
                    }
                });
            },
            error: (err) => {
                console.error('Fout bij updaten van orderitems:', err);
            }
        });
    }



    cancelReturnRequest() {
        this.showReturnForm = false;
    }

    addDays(dateStr: string, days: number): string {
        const date = new Date(dateStr);
        date.setDate(date.getDate() + days);
        return date.toISOString().split('T')[0];
    }
}
