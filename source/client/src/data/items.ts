export interface ItemDefinition {
    readonly id: string;
    readonly name: string;
    readonly desc: string;
    readonly icon: string;
    readonly healAmount?: number;
}

export interface WorldItem {
    id: string;
    kind: 'HEALTH_POTION' | string;
    x: number;
    y: number;
    expiresTick: number;
}

export interface GroundItem {
    id: string;
    itemId: string;
    x: number;
    y: number;
}

// Danh mục vật phẩm cố định; vật phẩm rơi trên bản đồ được đồng bộ từ máy chủ qua WorldItem hoặc GroundItem.
export const ITEMS: readonly ItemDefinition[] = [
    {
        id: 'HEALTH_POTION',
        name: 'Bình máu',
        desc: 'Hồi phục ngay 30 HP (tối đa 100 HP). Tồn tại 20 giây trên mặt đất.',
        icon: '/assets/items/health-potion.png',
        healAmount: 30
    },
    { id: 'health-potion', name: 'Bình máu', desc: 'Bình hồi máu.', icon: '/assets/items/health-potion.png', healAmount: 30 },
    { id: 'cancau', name: 'Cần câu', desc: 'Vũ khí cần câu.', icon: '/assets/items/cancau.png' },
    { id: 'xuong', name: 'Xương', desc: 'Vũ khí xương.', icon: '/assets/items/xuong.png' },
    { id: 'riu', name: 'Rìu', desc: 'Vũ khí rìu.', icon: '/assets/items/riu.png' },
    { id: 'gay', name: 'Gậy', desc: 'Vũ khí gậy.', icon: '/assets/items/gay.png' },
    { id: 'daikiem', name: 'Đại kiếm', desc: 'Vũ khí đại kiếm.', icon: '/assets/items/daikiem.png' },
];

export function getItemDefinition(kind: string): ItemDefinition | undefined {
    return ITEMS.find(item => item.id === kind || item.id === kind.toLowerCase());
}

export function replaceDropSnapshot(store: Map<string, GroundItem>, raw: unknown): void {
    if (!Array.isArray(raw)) return;
    const next = new Map<string, GroundItem>();
    for (const entry of raw) {
        if (!entry || typeof entry.id !== 'string'
            || !ITEMS.some(item => item.id === entry.itemId)
            || !Number.isInteger(entry.x) || !Number.isInteger(entry.y)) return;
        next.set(entry.id, { id: entry.id, itemId: entry.itemId, x: entry.x, y: entry.y });
    }
    store.clear();
    next.forEach((item, id) => store.set(id, item));
}
