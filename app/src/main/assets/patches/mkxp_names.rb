# Games made for the original mkxp use its MKXP module. mkxp-z has the same functions under
# System and Input. raw_key_states was a string of bytes there and is an array here.
module MKXP
  class << self
    def raw_key_states
      Input.raw_key_states.map { |down| down ? 1 : 0 }.pack('C*')
    end

    def mouse_in_window
      Input.mouse_in_window
    end

    def puts(*args)
      System.puts(*args)
    end

    def data_directory(*args)
      System.data_directory(*args)
    end
  end
end unless defined?(MKXP)
