package entity;

public enum VaiTroTK {
	QUAN_LY("Quản lý"), BAN_HANG("Bán hàng"), CHAM_SOC("Chăm sóc");
	private final String moTa;

	private VaiTroTK(String moTa) {
		this.moTa = moTa;
	}

	public String getMoTa() {
		return moTa;
	}
	
	public String toString() {
        return moTa;
    }
}
